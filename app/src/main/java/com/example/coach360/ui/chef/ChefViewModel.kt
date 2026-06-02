package com.example.coach360.ui.chef

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.graphics.scale
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.database.AppDatabase
import com.example.coach360.utils.api.ChefAiService
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChefAIViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.chefArchiveDao()
    private val userStore = UserStore(application)
    private val chefAiService = ChefAiService(apiKey = "AIzaSyAs95yLdoTf_N_Vll1l5eQonrr2p1hN4Vg")

    // State
    private val _uiState = MutableStateFlow<ChefUiState>(ChefUiState.Initial)
    val uiState = _uiState.asStateFlow()

    // Track saved status locally to prevent button flickering/resetting
    var isResponseSaved by mutableStateOf(false)
        private set

    // Archive Flow
    val archivedRecipes = dao.getAllArchives()

    init {
        // Load Draft on Startup
        viewModelScope.launch {
            val savedDraft = userStore.userFlow.first().chefDraft
            if (savedDraft.isNotEmpty()) {
                _uiState.value = ChefUiState.Success(savedDraft)
            }
        }
    }

    fun analyzeImage(originalBitmap: Bitmap, language: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = ChefUiState.Loading
            isResponseSaved = false

            try {
                // Resize the image first
                val resizedBitmap = resizeBitmap(originalBitmap)

                // Call our new Service module
                val resultText = chefAiService.analyzeFoodImage(resizedBitmap, language)

                if (resultText != null) {
                    // 1. Update UI
                    _uiState.value = ChefUiState.Success(resultText)

                    // 2. Persist Draft Automatically
                    userStore.updateUserData { it.copy(chefDraft = resultText) }
                } else {
                    _uiState.value = ChefUiState.Error("AI returned no text. Please try again.")
                }
            } catch (e: Exception) {
                _uiState.value = ChefUiState.Error(e.localizedMessage ?: "Connection Error")
            }
        }
    }

    // --- ACTIONS ---
    fun saveToArchive(content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentList = dao.getAllArchives().first()
            if (!currentList.any { it.content == content }) {
                val date = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date())
                dao.insert(ChefArchiveEntity(content = content, dateSaved = date))

                // Cloud Sync
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    val safeId = "archive_${System.currentTimeMillis()}"
                    com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("Users").document(uid).collection("ChefArchives").document(safeId)
                        .set(hashMapOf("content" to content, "dateSaved" to date), com.google.firebase.firestore.SetOptions.merge())
                }
                withContext(Dispatchers.Main) { isResponseSaved = true }
            }
        }
    }

    fun clearResponse() {
        viewModelScope.launch {
            // 1. Clear UI
            _uiState.value = ChefUiState.Initial
            isResponseSaved = false

            // 2. Clear Persistence
            userStore.updateUserData { it.copy(chefDraft = "") }
        }
    }

    fun deleteArchive(item: ChefArchiveEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Delete from Local DB
            dao.delete(item)

            // --- 2. REAL-TIME CLOUD DELETION ---
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                try {
                    // MAGIC FIX: Firebase cannot use .whereEqualTo() on large AI text!
                    // So we fetch the recipes, find the exact match manually, and delete it.
                    val snapshot = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("Users").document(uid)
                        .collection("ChefArchives")
                        .get()
                        .await()

                    for (doc in snapshot.documents) {
                        if (doc.getString("content") == item.content) {
                            doc.reference.delete().await()
                            break // Found and deleted! Stop looping.
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun resizeBitmap(source: Bitmap, maxLength: Int = 768): Bitmap {
        try {
            if (source.height <= maxLength && source.width <= maxLength) return source
            val aspectRatio = source.width.toDouble() / source.height.toDouble()
            val targetWidth = if (source.width > source.height) maxLength else (maxLength * aspectRatio).toInt()
            val targetHeight = if (source.width > source.height) (maxLength / aspectRatio).toInt() else maxLength
            return source.scale(targetWidth, targetHeight)
        } catch (_: Exception) { return source }
    }
}

// Helper Objects
sealed class ChefUiState {
    object Initial : ChefUiState()
    object Loading : ChefUiState()
    data class Success(val recipeText: String) : ChefUiState()
    data class Error(val message: String) : ChefUiState()
}

fun getBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { d, _, _ -> d.isMutableRequired = true }
    } catch (_: Exception) { null }
}

fun createCountImageFile(context: Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    return File.createTempFile("JPEG_${timeStamp}_", ".jpg", context.externalCacheDir)
}

fun formatText(raw: String): String {
    return raw
        .replace("**", "")
        .replace("##", "")
        .replace("* ", "•")
        .trim()
}
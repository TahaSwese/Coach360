package com.example.coach360.ui.chef

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.MainBottomBar
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.scale
import com.example.coach360.R
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.flow.first
import com.example.coach360.base.BaseActivity
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.MainChefScreen
import com.example.coach360.ui.components.SavedRecipesScreen
import com.example.coach360.ui.components.V0Emerald
import kotlinx.coroutines.withContext

class ChefActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {

                ChefScreenContent(onBack = {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
@Composable
fun ChefScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val viewModel: ChefAIViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Navigation State (False = Main Screen, True = Archive Screen)
    var showArchive by remember { mutableStateOf(false) }

    // --- NAVIGATION LOGIC ---
    fun navToHome() {
        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        context.startActivity(intent)
        (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
    fun navToReports() {
        val intent = Intent(context, ReportsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        context.startActivity(intent)
        (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)

    }
    fun navToChef() { /* Already Here */ }
    fun navToAbout() {
        val intent = Intent(context, AboutActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        context.startActivity(intent)
        (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    BackHandler {
        navToHome()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (showArchive) "Saved Recipes" else "Smart Chef AI",
                onBack = { if (showArchive) showArchive = false else navToHome() },
                actions = {
                    if (!showArchive) {
                        IconButton(onClick = { showArchive = true }) {
                            Icon(Icons.Default.Bookmarks, contentDescription = "Saved", tint = V0Emerald)
                        }
                    }
                }
            )
        },
        containerColor = Color(0xFFF8F9FB),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                MainBottomBar(
                    currentScreen = BottomNavScreen.CHEF,
                    onHomeClick = { navToHome() },
                    onReportsClick = { navToReports() },
                    onChefClick = { navToChef() },
                    onCoachesClick = {
                        val intent =
                            Intent(context, com.example.coach360.ui.chat.ChatScreen::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        context.startActivity(intent)
                        (context as? android.app.Activity)?.overridePendingTransition(
                            R.anim.fade_in,
                            R.anim.fade_out
                        )
                    },
                    onAboutClick = { navToAbout() }
                )
            }
        }
    ) { paddingValues ->

        Box(modifier = Modifier.padding(paddingValues)) {
            if (showArchive) {
                // Show Archive Screen
                SavedRecipesScreen(viewModel)
            } else {
                // Show Main AI Screen
                MainChefScreen(viewModel, context, uiState)
            }
        }
    }
}
// ----------------------------------------------------
// VIEWMODELS
// ----------------------------------------------------

class ChefAIViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.chefArchiveDao()
    private val userStore = UserStore(application)
    private val apiKey = "AIzaSyC1Fl8ki6-TdO9NhNREo5QZAZi4yWRJp98"
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey
    )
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
    fun analyzeImage(originalBitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = ChefUiState.Loading
            isResponseSaved = false

            try {
                val resizedBitmap = resizeBitmap(originalBitmap, 1024)
                val inputContent = content {
                    image(resizedBitmap)
                    text("You are an expert Fitness Chef, And an expert Nutritionist. "+
                            "Identify this food/ingredients. "+
                            "Try to respond quickly. "+
                            "answer in Arabic language, Use correct Arabic terminology, use spaces between each Recipe if possible."+
                            "Provide: 1. The Food Name. 2. Estimated Calories/Macros. 3. Four Healthy Recipe Ideas/Variations  4.Use emojis if possible not everytime.")
                }
                val response = generativeModel.generateContent(inputContent)

                response.text?.let { resultText ->
                    // 1. Update UI
                    _uiState.value = ChefUiState.Success(resultText)

                    // 2. Persist Draft Automatically
                    userStore.updateUserData { it.copy(chefDraft = resultText) }

                } ?: run {
                    _uiState.value = ChefUiState.Error("AI returned no text.")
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

                // NEW: Cloud Sync
                val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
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
            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                // Find the recipe in the cloud that matches this text and delete it
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("Users").document(uid)
                    .collection("ChefArchives")
                    .whereEqualTo("content", item.content)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        for (doc in snapshot.documents) {
                            doc.reference.delete()
                        }
                    }
            }
        }
    }
    private fun resizeBitmap(source: Bitmap, maxLength: Int): Bitmap {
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
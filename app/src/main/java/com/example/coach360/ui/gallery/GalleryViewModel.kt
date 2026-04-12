package com.example.coach360.ui.gallery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.gallery.ProgressPhotoEntity
import com.example.coach360.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).galleryDao()
    private val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val photos = dao.getUserPhotos(currentUid)
    private val _selection = MutableStateFlow<List<ProgressPhotoEntity>>(emptyList())
    val selection = _selection.asStateFlow()

    private fun uploadPhotoToCloud(entity: ProgressPhotoEntity) {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            val file = File(entity.filePath)
            if (file.exists()) {
                val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath) ?: return
                val baos = java.io.ByteArrayOutputStream()
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 40, baos)
                val base64Image = android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.NO_WRAP)

                val cloudPhotoData = hashMapOf(
                    "dateAdded" to entity.dateAdded, "timestamp" to entity.timestamp,
                    "note" to entity.note, "imageData" to base64Image
                )
                com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("Users").document(uid)
                    .collection("ProgressPhotos").document("photo_${entity.timestamp}")
                    .set(cloudPhotoData, com.google.firebase.firestore.SetOptions.merge())
            }
        } catch(_: Exception) {}
    }

    /**
     * Toggles selection. If 2 are already selected, it removes the oldest one.
     */
    fun toggleSelection(photo: ProgressPhotoEntity) {
        val currentList = _selection.value.toMutableList()
        if (currentList.contains(photo)) {
            currentList.remove(photo)
        } else {
            if (currentList.size < 2) {
                currentList.add(photo)
            } else {
                currentList.removeAt(0) // Remove first selected (FIFO)
                currentList.add(photo)
            }
        }
        _selection.value = currentList
    }

    /**
     * Registers the photo in the database after the Camera has saved it.
     */
    fun registerPhotoWithDate(file: File, dateString: String, timestamp: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertPhoto(ProgressPhotoEntity(
                filePath = file.absolutePath,
                dateAdded = dateString,
                timestamp = timestamp,
                userId = currentUid
            ))
            uploadPhotoToCloud(ProgressPhotoEntity(
                0,
                file.absolutePath,
                dateString,
                System.currentTimeMillis(),
                "",
                currentUid
            ))
        }
    }
    fun registerPhotoInDb(file: File) {
        viewModelScope.launch(Dispatchers.IO) {
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            dao.insertPhoto(ProgressPhotoEntity(
                filePath = file.absolutePath,
                dateAdded = sdf.format(Date()),
                timestamp = System.currentTimeMillis(),
                userId = currentUid
            ))
            uploadPhotoToCloud(ProgressPhotoEntity(
                0,
                file.absolutePath,
                sdf.format(Date()),
                System.currentTimeMillis(),
                "",
                currentUid
            ))
        }
    }

    fun deletePhoto(photo: ProgressPhotoEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Delete actual file from phone storage
            val file = File(photo.filePath)
            if (file.exists()) file.delete()

            // 2. Delete from selection if active
            if (_selection.value.contains(photo)) {
                toggleSelection(photo)
            }

            // 3. Delete from Local DB
            dao.deletePhoto(photo)

            // --- 4. REAL-TIME CLOUD DELETION ---
            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                // Delete using both the new ID format and old fallback format just to be safe
                db.collection("Users").document(uid).collection("ProgressPhotos").document("photo_${photo.timestamp}").delete()
                db.collection("Users").document(uid).collection("ProgressPhotos").document("photo_${photo.timestamp}_${photo.id}").delete()
            }
        }
    }
}
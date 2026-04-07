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

            // 3. Delete from DB
            dao.deletePhoto(photo)
        }
    }
}
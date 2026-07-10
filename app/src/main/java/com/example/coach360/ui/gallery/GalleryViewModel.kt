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
import androidx.core.graphics.scale
import kotlinx.coroutines.tasks.await


class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).galleryDao()
    private val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val photos = dao.getUserPhotos(currentUid)
    private val _selection = MutableStateFlow<List<ProgressPhotoEntity>>(emptyList())
    val selection = _selection.asStateFlow()
    /**
     * Uploads the photo to Cloudinary and saves the URL to Firestore.
     */
    private fun uploadPhotoToCloud(entity: ProgressPhotoEntity) {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return
        val file = File(entity.filePath)
        if (!file.exists()) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. LOCAL COMPRESSION (Using standard Android Bitmap scaling)
                val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath) ?: return@launch
                val max = 1080
                val ratio = (max.toFloat() / bitmap.width).coerceAtMost(max.toFloat() / bitmap.height).coerceAtMost(1f)
                val scaledWidth = (ratio * bitmap.width).toInt()
                val scaledHeight = (ratio * bitmap.height).toInt()

                // FIXED: Standard Android scaling method
                val scaled = bitmap.scale(scaledWidth, scaledHeight)

                // Overwrite the original file with the compressed version.
                // This guarantees the file exists permanently for Cloudinary to upload when internet returns!
                val os = java.io.FileOutputStream(file)
                scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, os)
                os.flush()
                os.close()

                // 2. GUARANTEED CLOUDINARY UPLOAD
                com.cloudinary.android.MediaManager.get().upload(file.absolutePath)
                    .unsigned("coach360") // Make sure this matches your preset name
                    .option("folder", "BodyProgress")

                    // 1. Set the time window (When to run)
                    .constrain(com.cloudinary.android.policy.TimeWindow.immediate())
                    // 2. Set the upload policy (Constraints like network and retries)
                    .policy(com.cloudinary.android.policy.UploadPolicy.Builder()
                        .networkPolicy(com.cloudinary.android.policy.UploadPolicy.NetworkType.ANY)
                        .maxRetries(10)
                        .build()
                    )

                    .callback(object : com.cloudinary.android.callback.UploadCallback {
                        override fun onStart(requestId: String?) {}
                        override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                        override fun onReschedule(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {}

                        override fun onError(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {
                            // We do nothing here. Cloudinary's policy will automatically retry it later!
                        }

                        override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                            val url = resultData?.get("secure_url")?.toString() ?: return

                            // 3. SAVE SECURE URL TO FIRESTORE
                            val cloudPhotoData = hashMapOf(
                                "dateAdded" to entity.dateAdded,
                                "timestamp" to entity.timestamp,
                                "note" to entity.note,
                                "imageUrl" to url // Saved perfectly as a URL!
                            )
                            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                .collection("Users").document(uid)
                                .collection("ProgressPhotos").document("photo_${entity.timestamp}")
                                .set(cloudPhotoData, com.google.firebase.firestore.SetOptions.merge())
                        }
                    }).dispatch()

            } catch (e: Exception) { e.printStackTrace() }
        }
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
            val count = dao.getUserPhotoCount(currentUid)
            if (count >= 4) {
                if (file.exists()) file.delete()
                return@launch
            }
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
            val count = dao.getUserPhotoCount(currentUid)
            if (count >= 4) {
                if (file.exists()) file.delete()
                return@launch
            }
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
                try {
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    // .await() forces Firebase to register the deletion before the code continues!
                    db.collection("Users").document(uid).collection("ProgressPhotos").document("photo_${photo.timestamp}").delete().await()
                    db.collection("Users").document(uid).collection("ProgressPhotos").document("photo_${photo.timestamp}_${photo.id}").delete().await()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
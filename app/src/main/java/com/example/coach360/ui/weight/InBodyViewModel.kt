package com.example.coach360.ui.weight

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.coach360.data.body.InBodyEntity
import com.example.coach360.database.AppDatabase
import com.example.coach360.utils.api.InBodyAiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InBodyViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.inBodyDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val aiService = InBodyAiService("AIzaSyC1Fl8ki6-TdO9NhNREo5QZAZi4yWRJp98")

    private val _records = MutableStateFlow<List<InBodyEntity>>(emptyList())
    val records = _records.asStateFlow()

    init {
        val uid = auth.currentUser?.uid ?: ""
        viewModelScope.launch(Dispatchers.IO) { dao.getUserRecords(uid).collect { _records.value = it } }
    }

    fun addRecord(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val localPath = copyToInternalStorage(context, uri) ?: return@launch
            val uid = auth.currentUser?.uid ?: return@launch
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            val ts = System.currentTimeMillis()

            // 1. Save Locally Fast
            val record = InBodyEntity(filePath = localPath, dateAdded = dateStr, timestamp = ts, userId = uid)
            val id = dao.insertRecord(record).toInt()

            // 2. Upload to Cloudinary & Firebase
            MediaManager.get().upload(localPath)
                .unsigned("coach360")
                .option("folder", "InBodyRecords")
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String?) {}
                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        // Log error for debugging
                        android.util.Log.e("InBodyUpload", "Cloudinary upload failed: ${error?.description}")
                    }
                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
                    override fun onSuccess(requestId: String?, resultData: MutableMap<Any?, Any?>?) {
                        val url = resultData?.get("secure_url") as? String ?: return
                        viewModelScope.launch(Dispatchers.IO) {
                            dao.updateFilePath(id, url)
                            firestore.collection("Users").document(uid).collection("InBodyRecords").document(ts.toString())
                                .set(mapOf("imageUrl" to url, "timestamp" to ts, "dateAdded" to dateStr))
                        }
                    }
                }).dispatch()
        }
    }

    fun deleteRecord(record: InBodyEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteRecord(record)
            val uid = auth.currentUser?.uid ?: return@launch
            try {
                firestore.collection("Users").document(uid).collection("InBodyRecords").document(record.timestamp.toString()).delete().await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun analyzeExisting(context: Context, path: String, language: String, onResult: (String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val loader = coil.ImageLoader(context)
                val request = ImageRequest.Builder(context).data(path).allowHardware(false).build()
                val result = (loader.execute(request) as? SuccessResult)?.drawable
                val bitmap = (result as? android.graphics.drawable.BitmapDrawable)?.bitmap

                if (bitmap != null) {
                    val report = aiService.analyzeInBody(bitmap, language)
                    withContext(Dispatchers.Main) { onResult(report) }
                } else withContext(Dispatchers.Main) { onResult(null) }
            } catch (_: Exception) { withContext(Dispatchers.Main) { onResult(null) } }
        }
    }

    private fun copyToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val file = File(context.filesDir, "INBODY_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }
            file.absolutePath
        } catch (_: Exception) { null }
    }
}
package com.example.coach360.utils.media

import android.app.DownloadManager
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.net.toUri
import java.io.File
import java.io.FileOutputStream

/**
 * Checks if a selected video URI has a duration of 20 seconds or less. تقدر تغير لو تبي
 */
fun checkVideoDuration(context: Context, uri: Uri): Boolean {
    return try {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, uri)
        val timeStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        val durationMs = timeStr?.toLong() ?: 0L
        retriever.release()
        durationMs <= 20000L // 20 seconds
    } catch (_: Exception) {
        false
    }
}

/**
 * Copies a content URI to a temporary file in the app's cache directory.
 * Useful for preparing files for Cloudinary or Firebase Storage uploads.
 */
fun copyUriToFile(context: Context, uri: Uri, prefix: String, ext: String): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File.createTempFile(prefix, ext, context.cacheDir)
        val outputStream = FileOutputStream(file)

        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }

        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

/**
 * Enqueues a download request using the Android DownloadManager to save
 * an image or video directly to the device's public Downloads directory.
 */
fun downloadMediaToDevice(context: Context, url: String, isVideo: Boolean) {
    // 1. Show a Toast to inform the user that the download has started
    Toast.makeText(context, "Downloading started... ⏳", Toast.LENGTH_SHORT).show()
    val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val extension = if (isVideo) ".mp4" else ".jpg"
    val fileName = "Coach360_${System.currentTimeMillis()}$extension"

    val request = DownloadManager.Request(url.toUri()).apply {
        setMimeType(if (isVideo) "video/mp4" else "image/jpeg")

        // Control how the download appears in the notification shade
        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        setTitle("Coach 360 ")

        // 2. Add a description (this appears under the title in the notification)
        setDescription("Downloading ${if (isVideo) "video" else "image"}...")

        setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
    }

    downloadManager.enqueue(request)
}
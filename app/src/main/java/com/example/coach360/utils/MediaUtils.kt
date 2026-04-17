package com.example.coach360.utils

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
 * Checks if a selected video URI has a duration of 15 seconds or less. تقدر تغير لو تبي
 */
fun isVideoUnder30Seconds(context: Context, uri: Uri): Boolean {
    return try {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, uri)
        val timeStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        val durationMs = timeStr?.toLong() ?: 0L
        retriever.release()
        durationMs <= 15000L // 15 seconds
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
    try {
        val request = DownloadManager.Request(url.toUri()).apply {
            setTitle(if (isVideo) "Video Download" else "Image Download")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)

            val fileName = "Coach360_${System.currentTimeMillis()}" + if (isVideo) ".mp4" else ".jpg"
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }

        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        manager.enqueue(request)

        Toast.makeText(context, "Downloading to Gallery...", Toast.LENGTH_SHORT).show()
    } catch (_: Exception) {
        Toast.makeText(context, "Download failed", Toast.LENGTH_SHORT).show()
    }
}
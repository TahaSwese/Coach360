package com.example.coach360.utils.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream

object WorkoutExporter {

    /**
     * Converts a recorded GraphicsLayer to an Android Bitmap and saves it to local device storage.
     *
     * @param context Application context.
     * @param graphicsLayer The layer that recorded the Composable draw steps.
     * @return Boolean representing whether the operation succeeded.
     */
    suspend fun saveTableToStorage(context: Context, graphicsLayer: GraphicsLayer): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Convert GraphicsLayer directly to an Android Bitmap
                val imageBitmap = graphicsLayer.toImageBitmap()
                val bitmap = imageBitmap.asAndroidBitmap()

                val filename = "Workout_Plan_${System.currentTimeMillis()}.png"
                var outputStream: OutputStream?

                // 2. Configure MediaStore values
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        // Android 10 and above: Save directly to the public Pictures folder
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Coach360")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }

                val imageUri = context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )

                if (imageUri != null) {
                    outputStream = context.contentResolver.openOutputStream(imageUri)
                    if (outputStream != null) {
                        // 3. Compress and write the Bitmap
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                        outputStream.flush()
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        // Release the file lock so other applications can see it
                        contentValues.clear()
                        contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                        context.contentResolver.update(imageUri, contentValues, null, null)
                    }
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
}

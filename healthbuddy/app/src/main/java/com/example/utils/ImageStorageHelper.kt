package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

object ImageStorageHelper {
    private const val TAG = "ImageStorageHelper"

    /**
     * Copy and compress Uri content to local storage.
     */
    fun saveUriToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            if (inputStream == null) return null

            // Load and compress Bitmap to optimize storage
            val bitmap = BitmapFactory.decodeStream(inputStream) ?: return null
            inputStream.close()

            saveBitmapToInternalStorage(context, bitmap)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving Uri to internal storage: ${e.message}", e)
            null
        }
    }

    /**
     * Compress photo and save to standard application storage folder.
     */
    fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String? {
        val directory = File(context.filesDir, "medication_photos")
        if (!directory.exists()) {
            directory.mkdirs()
        }

        val filename = "med_${UUID.randomUUID()}.jpg"
        val file = File(directory, filename)

        return try {
            val fos = FileOutputStream(file)
            // Compress image to 80% quality to optimize memory and space
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos)
            fos.flush()
            fos.close()
            
            // Also simulate background Firebase Storage cloud upload in try catch
            simulateFirebaseUpload(file)

            file.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Error saving bitmap to internal storage: ${e.message}", e)
            null
        }
    }

    private fun simulateFirebaseUpload(file: File) {
        // Safe simulation of Firebase Storage sync
        try {
            Log.d(TAG, "Syncing prescription file to firebase database simulation bucket: ${file.name}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload to remote Firebase Storage: ${e.message}")
        }
    }
}

package com.example.skipthatrope

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.InputStream

/**
 * Stores the user's profile photo inside the app's private storage.
 * The picked image is copied (and shrunk) so it keeps working even if the original is deleted from the gallery. */
object ProfileImage {

    private const val FILE_NAME = "profile_photo.jpg"
    private const val MAX_SIZE = 600 // pixels, plenty for the small circle

    /** Copies the picked image into the app. Returns true if it worked. */
    fun save(context: Context, uri: Uri): Boolean {
        return try {
            val resolver = context.contentResolver

            // Read the image size only, to decide how much to shrink it
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= MAX_SIZE && bounds.outHeight / (sample * 2) >= MAX_SIZE) {
                sample *= 2
            }

            // Decode the smaller version
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return false

            // Fix photos that were taken rotated (camera orientation)
            val rotation = resolver.openInputStream(uri)?.use { exifRotation(it) } ?: 0f
            val bitmap = if (rotation != 0f) {
                Bitmap.createBitmap(
                    decoded, 0, 0, decoded.width, decoded.height,
                    Matrix().apply { postRotate(rotation) }, true,
                )
            } else decoded

            // Save it
            File(context.filesDir, FILE_NAME).outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun load(context: Context): Bitmap? {
        val file = File(context.filesDir, FILE_NAME)
        return if (file.exists()) BitmapFactory.decodeFile(file.path) else null
    }

    fun delete(context: Context) {
        File(context.filesDir, FILE_NAME).delete()
    }

    private fun exifRotation(stream: InputStream): Float =
        when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
}

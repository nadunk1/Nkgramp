package com.nkgram.app

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.mutableStateListOf
import java.io.File
import java.io.FileOutputStream

object PhotoStore {

    val photos = mutableStateListOf<Uri>()

    fun add(uri: Uri) {
        if (!photos.contains(uri)) photos.add(0, uri)
    }

    /** Bitmap එකක් gallery එකට save කරනවා (protected media එකක් වුණත්). */
    fun saveToGallery(context: Context, bitmap: Bitmap, name: String = "Nkgram_${System.currentTimeMillis()}.jpg"): Boolean {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Nkgram")
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            true
        }.getOrDefault(false)
    }

    /** Cache file එකක් gallery එකට copy කරනවා. */
    fun saveFileToGallery(context: Context, file: File): Boolean {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "Nkgram_${System.currentTimeMillis()}.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Nkgram")
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
            true
        }.getOrDefault(false)
    }

    fun copyToCache(context: Context, uri: Uri): File? = runCatching {
        val dir = File(context.cacheDir, "protected").apply { mkdirs() }
        val file = File(dir, "p_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { input.copyTo(it) }
        }
        file
    }.getOrNull()
}

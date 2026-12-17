package com.nkgram.app

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore

object PhotoStore {

    fun saveImage(context: Context, source: Uri): Uri? {
        return try {
            val resolver = context.contentResolver

            val values = ContentValues().apply {
                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    "Nkgram_${System.currentTimeMillis()}.jpg"
                )
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/Nkgram"
                    )
                }
            }

            val destination = resolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: return null

            resolver.openInputStream(source).use { input ->
                resolver.openOutputStream(destination).use { output ->
                    if (input == null || output == null) return null
                    input.copyTo(output)
                }
            }

            destination
        } catch (_: Exception) {
            null
        }
    }
}

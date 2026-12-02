package cz.petlukdev.storetherating.data.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val fileName = "poster_${UUID.randomUUID()}.jpg"
        val file = File(context.filesDir, fileName)

        file.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        inputStream.close()
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun deleteImageFromInternalStorage(imagePath: String?) {
    if (imagePath.isNullOrBlank()) return
    try {
        val file = File(imagePath)
        if (file.exists()) {
            file.delete()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
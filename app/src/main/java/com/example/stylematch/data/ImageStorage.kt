package com.example.stylematch.data

import android.content.Context
import android.net.Uri
import java.io.File

/** Copie l'image choisie dans le stockage privé de l'app (les URI de la galerie sont temporaires). */
fun copyToInternalStorage(context: Context, uri: Uri): String {
    val file = File(context.filesDir, "img_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    }
    return file.absolutePath
}

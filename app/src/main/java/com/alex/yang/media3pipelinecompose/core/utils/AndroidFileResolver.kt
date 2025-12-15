package com.alex.yang.media3pipelinecompose.core.utils

import android.content.Context
import android.net.Uri
import java.io.File
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/14.
 *
 *
 */
class AndroidFileResolver @Inject constructor(
    private val context: Context
) {
    fun copyToCache(uri: Uri, nameHint: String): File {
        val cacheFile = File(context.cacheDir, "${System.currentTimeMillis()}_$nameHint")

        context.contentResolver
            .openInputStream(uri)
            ?.use { input ->
                cacheFile.outputStream().use { output -> input.copyTo(output) }
            }
            ?: throw IllegalArgumentException("Cannot open InputStream for uri=$uri")

        return cacheFile
    }
}
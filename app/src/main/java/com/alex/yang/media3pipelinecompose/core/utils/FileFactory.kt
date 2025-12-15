package com.alex.yang.media3pipelinecompose.core.utils

import android.content.Context
import android.util.Log
import java.io.File
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
class FileFactory @Inject constructor(
    private val context: Context
) {
    fun create(fileName: String): File {
        val dir = File(context.getExternalFilesDir(null), "media3_pipeline").apply { mkdirs() }
        return File(dir, "${System.currentTimeMillis()}_$fileName")
    }
}
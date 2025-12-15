package com.alex.yang.media3pipelinecompose.data.engine.util

import android.media.MediaMetadataRetriever
import android.util.Log
import java.io.File
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
class VideoMetadataReader @Inject constructor() {
    fun readSize(file: File): VideoSize? {
        val retriever = MediaMetadataRetriever()

        return try {
            retriever.setDataSource(file.absolutePath)

            val width = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                ?.toIntOrNull()

            val height = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull()

            if (width != null && height != null && width > 0 && height > 0) {
                VideoSize(width, height)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("DEBUG", "[DEBUG] readSize failed: ${e.message}", e)
            null
        } finally {
            retriever.release()
        }
    }

    data class VideoSize(val width: Int, val height: Int)
}
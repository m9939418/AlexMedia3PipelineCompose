package com.alex.yang.media3pipelinecompose.data.engine

import com.alex.yang.media3pipelinecompose.domain.model.MediaProgress
import kotlinx.coroutines.flow.Flow
import java.io.File

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
interface Media3Engine {
    fun extractAudioAac(
        input: File,
        output: File,
        audioBitrate: Int
    ): Flow<MediaProgress>

    fun compress720p(
        input: File,
        output: File,
        targetHeight: Int,
        videoBitrate: Int,
        audioBitrate: Int
    ): Flow<MediaProgress>

    fun trim(
        input: File,
        output: File,
        startMs: Long,
        endMs: Long
    ): Flow<MediaProgress>

    fun watermark(
        input: File,
        output: File,
        logo: File?,
        text: String?
    ): Flow<MediaProgress>

    fun cancel()
}
package com.alex.yang.media3pipelinecompose.domain.repository

import com.alex.yang.media3pipelinecompose.data.model.CompressParams
import com.alex.yang.media3pipelinecompose.data.model.ExtractAudioParams
import com.alex.yang.media3pipelinecompose.data.model.TrimParams
import com.alex.yang.media3pipelinecompose.data.model.WatermarkParams
import com.alex.yang.media3pipelinecompose.domain.model.MediaProgress
import kotlinx.coroutines.flow.Flow

/**
 * Created by AlexYang on 2025/12/14.
 *
 *
 */
interface MediaProcessingRepository {
    fun extractAudio(params: ExtractAudioParams): Flow<MediaProgress>
    fun compress(params: CompressParams): Flow<MediaProgress>
    fun trim(params: TrimParams): Flow<MediaProgress>
    fun watermark(params: WatermarkParams): Flow<MediaProgress>
    fun cancel()
}
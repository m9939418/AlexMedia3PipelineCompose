package com.alex.yang.media3pipelinecompose.data.repository

import com.alex.yang.media3pipelinecompose.core.utils.AndroidFileResolver
import com.alex.yang.media3pipelinecompose.core.utils.FileFactory
import com.alex.yang.media3pipelinecompose.data.engine.Media3Engine
import com.alex.yang.media3pipelinecompose.data.model.CompressParams
import com.alex.yang.media3pipelinecompose.data.model.ExtractAudioParams
import com.alex.yang.media3pipelinecompose.data.model.TrimParams
import com.alex.yang.media3pipelinecompose.data.model.WatermarkParams
import com.alex.yang.media3pipelinecompose.domain.model.MediaProgress
import com.alex.yang.media3pipelinecompose.domain.repository.MediaProcessingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
class MediaProcessingRepositoryImpl @Inject constructor(
    private val fileResolver: AndroidFileResolver,
    private val fileFactory: FileFactory,
    private val engine: Media3Engine
) : MediaProcessingRepository {

    override fun extractAudio(params: ExtractAudioParams): Flow<MediaProgress> {
        val input = fileResolver.copyToCache(params.inputUri, "input.mp4")
        val output = fileFactory.create("audio.m4a")

        return engine.extractAudioAac(input, output, params.audioBitrate)
    }

    override fun compress(params: CompressParams): Flow<MediaProgress> {
        val input = fileResolver.copyToCache(params.inputUri, "input.mp4")
        val output = fileFactory.create("compress.mp4")

        return engine.compress720p(
            input,
            output,
            params.targetHeight,
            params.videoBitrate,
            params.audioBitrate
        )
    }

    override fun trim(params: TrimParams): Flow<MediaProgress> {
        val input = fileResolver.copyToCache(params.inputUri, "input.mp4")
        val output = fileFactory.create("trim.mp4")

        return engine.trim(input, output, params.startMs, params.endMs)
    }

    override fun watermark(params: WatermarkParams): Flow<MediaProgress> {
        val input = fileResolver.copyToCache(params.inputUri, "input.mp4")
        val output = fileFactory.create("watermark.mp4")

        val logoFile = params.logoUri?.let {
            fileResolver.copyToCache(it, "logo.png")
        }

        return engine.watermark(input, output, logoFile, params.text)
    }

    override fun cancel() = engine.cancel()
}
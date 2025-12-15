package com.alex.yang.media3pipelinecompose.data.engine

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.AudioEncoderSettings
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.alex.yang.media3pipelinecompose.core.utils.DownloadsExporter
import com.alex.yang.media3pipelinecompose.data.engine.util.WatermarkEffectsFactory
import com.alex.yang.media3pipelinecompose.domain.model.MediaProgress
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.io.File
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
@UnstableApi
class Media3EngineImpl @Inject constructor(
    private val context: Context,
    private val downloadsExporter: DownloadsExporter,
    private val watermarkEffectsFactory: WatermarkEffectsFactory
) : Media3Engine {
    private var transformer: Transformer? = null

    override fun extractAudioAac(
        input: File,
        output: File,
        audioBitrate: Int
    ): Flow<MediaProgress> = runExport(
        input = input,
        output = output,
        buildEdited = { mediaItem ->
            EditedMediaItem.Builder(mediaItem)
                .setRemoveVideo(true)   // 移除 video
                .build()
        },
        buildTransformer = { listener ->
            Transformer.Builder(context)
                .setAudioMimeType(MimeTypes.AUDIO_AAC) // 輸出 AAC（m4a/mp4）
                .addListener(listener)
                .build()
        }
    )

    override fun compress720p(
        input: File,
        output: File,
        targetHeight: Int,
        videoBitrate: Int,
        audioBitrate: Int
    ): Flow<MediaProgress> = runExport(
        input = input,
        output = output,
        buildEdited = { mediaItem ->
            EditedMediaItem.Builder(mediaItem).build()
        },
        buildTransformer = { listener ->
            val encoderFactory = DefaultEncoderFactory.Builder(context)
                .setRequestedVideoEncoderSettings(
                    VideoEncoderSettings.Builder()
                        .setBitrate(videoBitrate)
                        .build()
                )
                .setRequestedAudioEncoderSettings(
                    AudioEncoderSettings.Builder()
                        .setBitrate(audioBitrate)
                        .build()
                )
                .build()

            Transformer.Builder(context)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setEncoderFactory(encoderFactory)
                .addListener(listener)
                .build()
        }
    )

    override fun trim(
        input: File,
        output: File,
        startMs: Long,
        endMs: Long
    ): Flow<MediaProgress> = runExport(
        input = input,
        output = output,
        buildEdited = { _ ->
            val clip = MediaItem.ClippingConfiguration.Builder()
                .setStartPositionMs(startMs)
                .setEndPositionMs(endMs)
                .build()

            val clipMediaItem = MediaItem.Builder()
                .setUri(input.toUri())
                .setClippingConfiguration(clip)
                .build()

            EditedMediaItem.Builder(clipMediaItem)
                .build()
        },
        buildTransformer = { listener ->
            Transformer.Builder(context)
                .addListener(listener)
                .build()
        }
    )

    override fun watermark(
        input: File,
        output: File,
        logo: File?,
        text: String?
    ): Flow<MediaProgress> = runExport(
        input = input,
        output = output,
        buildEdited = { mediaItem ->
            val effects = watermarkEffectsFactory.create(
                inputVideo = input,
                logo = logo,
                text = text,
                logoAlpha = 0.3f,
                textAlpha = 0.5f,
                textSizeSp = 16,
                logoWidthRatio = 0.6f
            )

            EditedMediaItem.Builder(mediaItem)
                .setEffects(effects)
                .build()
        },
        buildTransformer = { listener ->
            Transformer.Builder(context)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .addListener(listener)
                .build()
        }
    )

    override fun cancel() {
        transformer?.cancel()
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun runExport(
        input: File,
        output: File,
        buildEdited: (MediaItem) -> EditedMediaItem,
        buildTransformer: (Transformer.Listener) -> Transformer
    ) = callbackFlow {
        trySend(MediaProgress(0, MediaProgress.Phase.PREPARING, "Preparing"))

        val mediaItem = MediaItem.fromUri(input.toUri())
        val edited = buildEdited(mediaItem)

        val listener = object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                Log.d(
                    "DEBUG",
                    "[DEBUG] Export DONE output=${output.absolutePath}, exists=${output.exists()}, size=${output.length()}"
                )

                val mimeType = when (output.extension.lowercase()) {
                    "m4a" -> "audio/mp4"
                    "mp4" -> "video/mp4"
                    else -> "application/octet-stream"
                }

                val downloadsUri = downloadsExporter.export(
                    sourceFile = output,
                    displayName = output.name,
                    mimeType = mimeType
                )
                Log.d("DEBUG", "[DEBUG] Saved to Downloads uri=$downloadsUri mime=$mimeType")

                trySend(MediaProgress(100, MediaProgress.Phase.DONE, "Completed"))
                close()
            }

            override fun onError(
                composition: Composition,
                exportResult: ExportResult,
                exportException: ExportException
            ) {
                trySend(MediaProgress(0, MediaProgress.Phase.FAILED, exportException.message))
                close(exportException)
            }
        }

        transformer = buildTransformer(listener)

        transformer!!.start(edited, output.absolutePath)

        val holder = ProgressHolder()
        while (!isClosedForSend) {
            val state = transformer!!.getProgress(holder)
            if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                trySend(MediaProgress(holder.progress, MediaProgress.Phase.RUNNING))
            }
            delay(250)
        }

        awaitClose { transformer?.cancel() }
    }
}
package com.alex.yang.media3pipelinecompose.data.model

import android.net.Uri

/**
 * Created by AlexYang on 2025/12/14.
 *
 *
 */
data class ExtractAudioParams(
    val inputUri: Uri,
    val audioBitrate: Int = 192_000
)

data class CompressParams(
    val inputUri: Uri,
    val targetHeight: Int = 720,
    val videoBitrate: Int = 1_500_000,
    val audioBitrate: Int = 128_000
)

data class TrimParams(
    val inputUri: Uri,
    val startMs: Long,
    val endMs: Long
)

data class WatermarkParams(
    val inputUri: Uri,
    val logoUri: Uri? = null,
    val text: String? = "AlexYang"
)
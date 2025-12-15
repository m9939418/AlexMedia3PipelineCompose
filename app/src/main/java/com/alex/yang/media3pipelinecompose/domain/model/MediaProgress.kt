package com.alex.yang.media3pipelinecompose.domain.model

/**
 * Created by AlexYang on 2025/12/14.
 *
 *
 */
data class MediaProgress(
    val percent: Int,
    val phase: Phase,
    val message: String? = null
) {
    enum class Phase { PREPARING, RUNNING, DONE, FAILED, CANCELED }
}
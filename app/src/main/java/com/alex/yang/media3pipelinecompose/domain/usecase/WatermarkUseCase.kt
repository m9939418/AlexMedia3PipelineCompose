package com.alex.yang.media3pipelinecompose.domain.usecase

import com.alex.yang.media3pipelinecompose.data.model.WatermarkParams
import com.alex.yang.media3pipelinecompose.domain.repository.MediaProcessingRepository
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/14.
 *
 *
 */
class WatermarkUseCase @Inject constructor(
    private val repository: MediaProcessingRepository
) {
    operator fun invoke(params: WatermarkParams) = repository.watermark(params)
}
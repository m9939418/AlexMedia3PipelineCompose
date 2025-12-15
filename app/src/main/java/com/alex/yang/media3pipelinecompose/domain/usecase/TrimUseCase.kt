package com.alex.yang.media3pipelinecompose.domain.usecase

import com.alex.yang.media3pipelinecompose.data.model.TrimParams
import com.alex.yang.media3pipelinecompose.domain.repository.MediaProcessingRepository
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/14.
 *
 *
 */
class TrimUseCase @Inject constructor(
    private val repository: MediaProcessingRepository
) {
    operator fun invoke(params: TrimParams) = repository.trim(params)
}
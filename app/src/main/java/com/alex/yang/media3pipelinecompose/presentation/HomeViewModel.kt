package com.alex.yang.media3pipelinecompose.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alex.yang.media3pipelinecompose.data.model.CompressParams
import com.alex.yang.media3pipelinecompose.data.model.ExtractAudioParams
import com.alex.yang.media3pipelinecompose.data.model.TrimParams
import com.alex.yang.media3pipelinecompose.data.model.WatermarkParams
import com.alex.yang.media3pipelinecompose.domain.model.MediaProgress
import com.alex.yang.media3pipelinecompose.domain.repository.MediaProcessingRepository
import com.alex.yang.media3pipelinecompose.domain.usecase.CompressUseCase
import com.alex.yang.media3pipelinecompose.domain.usecase.ExtractAudioUseCase
import com.alex.yang.media3pipelinecompose.domain.usecase.TrimUseCase
import com.alex.yang.media3pipelinecompose.domain.usecase.WatermarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val extractAudioUseCase: ExtractAudioUseCase,
    private val compressUseCase: CompressUseCase,
    private val trimUseCase: TrimUseCase,
    private val watermarkUseCase: WatermarkUseCase,
    private val repository: MediaProcessingRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    private var job: Job? = null

    fun setInput(uri: Uri) {
        _uiState.update { it.copy(inputUri = uri, error = null) }
    }

    fun setLogo(uri: Uri?) {
        _uiState.update { it.copy(logoUri = uri) }
    }

    fun runExtractAudio() = runFlow {
        extractAudioUseCase(ExtractAudioParams(requireInput()))
    }

    fun runCompress(videoBitrate: Int = 1_500_000) =
        runFlow {
            compressUseCase(
                CompressParams(
                    requireInput(),
                    targetHeight = 720,
                    videoBitrate = videoBitrate
                )
            )
        }

    fun runTrim(startMs: Long, endMs: Long) =
        runFlow {
            trimUseCase(TrimParams(requireInput(), startMs, endMs))
        }

    fun runWatermark(text: String = "AlexYang") =
        runFlow {
            watermarkUseCase(
                WatermarkParams(
                    requireInput(),
                    logoUri = _uiState.value.logoUri,
                    text = text
                )
            )
        }

    fun cancel() {
        repository.cancel()
        job?.cancel()
        _uiState.update { it.copy(progress = 0, running = false, message = "Canceled") }
    }

    private fun runFlow(flowBuilder: () -> Flow<MediaProgress>) {
        job?.cancel()
        job = viewModelScope.launch {
            flowBuilder()
                .onStart {
                    _uiState.update {
                        it.copy(
                            running = true,
                            progress = 0,
                            message = "Preparing",
                            error = null
                        )
                    }
                }
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            running = false,
                            error = e.message,
                            message = "Failed"
                        )
                    }
                }
                .collect { progress ->
                    _uiState.update {
                        it.copy(
                            running = progress.phase == MediaProgress.Phase.PREPARING ||
                                    progress.phase == MediaProgress.Phase.RUNNING,
                            progress = progress.percent,
                            message = progress.message
                        )
                    }
                }
        }
    }

    private fun requireInput(): Uri =
        _uiState.value.inputUri ?: throw IllegalStateException("Please pick a video first.")

    data class UiState(
        val inputUri: Uri? = null,
        val logoUri: Uri? = null,
        val running: Boolean = false,
        val progress: Int = 0,
        val message: String? = null,
        val error: String? = null
    )
}
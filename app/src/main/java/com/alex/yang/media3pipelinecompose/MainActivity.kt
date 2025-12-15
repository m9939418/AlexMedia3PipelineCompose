package com.alex.yang.media3pipelinecompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alex.yang.media3pipelinecompose.presentation.HomeScreen
import com.alex.yang.media3pipelinecompose.presentation.HomeViewModel
import com.alex.yang.media3pipelinecompose.ui.theme.AlexMedia3PipelineComposeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlexMedia3PipelineComposeTheme {
                val viewModel = hiltViewModel<HomeViewModel>()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                HomeScreen(
                    state = state,
                    onVideoSelect = viewModel::setInput,
                    onLogoSelect = viewModel::setLogo,
                    onExtractAudioClick = viewModel::runExtractAudio,
                    onCompressClick = viewModel::runCompress,
                    onTrimClick = viewModel::runTrim,
                    onWatermarkClick = viewModel::runWatermark,
                    onCancelClick = viewModel::cancel
                )
            }
        }
    }
}
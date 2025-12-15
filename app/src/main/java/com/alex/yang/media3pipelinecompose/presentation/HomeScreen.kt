package com.alex.yang.media3pipelinecompose.presentation

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alex.yang.media3pipelinecompose.presentation.component.ActionCard
import com.alex.yang.media3pipelinecompose.ui.theme.AlexMedia3PipelineComposeTheme

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    state: HomeViewModel.UiState,
    onVideoSelect: (Uri) -> Unit = {},
    onLogoSelect: (Uri?) -> Unit = {},
    onExtractAudioClick: () -> Unit = {},
    onCompressClick: (videoBitrate: Int) -> Unit = {},
    onTrimClick: (Long, Long) -> Unit = { _, _ -> },
    onWatermarkClick: (String) -> Unit = {},
    onCancelClick: () -> Unit = {},
) {
    // UI inputs
    var trimStartMs by remember { mutableStateOf("0") }
    var trimEndMs by remember { mutableStateOf("2000") }
    var videoBitrate by remember { mutableStateOf("1500000") }
    var watermarkText by remember { mutableStateOf("AlexYang") }
    val canRun = !state.running && state.inputUri != null

    // Pick video
    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onVideoSelect(uri)
    }

    // Pick logo image
    val pickLogoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onLogoSelect(uri)
    }

    rememberTextFieldState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 60.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(style = MaterialTheme.typography.titleMedium, text = "請選擇影片")

                Text(
                    style = MaterialTheme.typography.bodySmall,
                    text = "Video: ${state.inputUri?.toString() ?: "Not selected"}"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { pickVideoLauncher.launch(arrayOf("video/*")) },
                        enabled = !state.running
                    ) { Text(text = "Pick Video") }
                }

                Text(style = MaterialTheme.typography.titleMedium, text = "Status")

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    progress = { (state.progress.coerceIn(0, 100) / 100f) }
                )

                Text(
                    style = MaterialTheme.typography.bodyMedium,
                    text = "Progress: ${state.progress}%"
                )
                Text(
                    style = MaterialTheme.typography.bodySmall,
                    text = "Message: ${state.message ?: "-"}"
                )

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.running,
                    onClick = onCancelClick
                ) { Text(text = "Cancel Running Job") }

                if (!state.error.isNullOrBlank()) {
                    Text(
                        text = "Error: ${state.error}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 抽音（MP4 → M4A）
            item {
                ActionCard(
                    title = "1. 抽音（MP4 → M4A）",
                    subtitle = "只保留音訊軌（AAC），輸出 .m4a，完成後存到 Downloads。",
                    enabled = canRun
                ) {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canRun,
                        onClick = onExtractAudioClick
                    ) { Text(text = "Run Extract Audio") }
                }
            }

            // 2. 壓縮（720p / Bitrate）
            item {
                ActionCard(
                    title = "2. 壓縮（720p / Bitrate）",
                    subtitle = "縮小解析度到 720p，並依設定控制碼率，輸出 .mp4。",
                    enabled = canRun
                ) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Video bitrate (bps)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = !state.running,
                        value = videoBitrate,
                        onValueChange = { videoBitrate = it.filter(Char::isDigit) }
                    )

                    Spacer(Modifier.height(8.dp))

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canRun,
                        onClick = {
                            val br = videoBitrate.toIntOrNull() ?: 1_500_000
                            onCompressClick(br)
                        }
                    ) { Text(text = "Run Compress") }
                }
            }

            // 3. 裁切（指定時間）
            item {
                ActionCard(
                    title = "3. 裁切（指定時間）",
                    subtitle = "依開始/結束時間（毫秒）裁切影片片段，輸出 .mp4。",
                    enabled = canRun
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            modifier = Modifier.weight(1f),
                            label = { Text(text = "Start (ms)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !state.running,
                            value = trimStartMs,
                            onValueChange = { trimStartMs = it.filter(Char::isDigit) }
                        )
                        OutlinedTextField(
                            modifier = Modifier.weight(1f),
                            label = { Text(text = "End (ms)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !state.running,
                            value = trimEndMs,
                            onValueChange = { trimEndMs = it.filter(Char::isDigit) }
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canRun,
                        onClick = {
                            val startMills = trimStartMs.toLongOrNull() ?: 0L
                            val endMills = trimEndMs.toLongOrNull() ?: 2_000L

                            onTrimClick(startMills, endMills)
                        }
                    ) { Text(text = "Run Trim") }
                }
            }

            // 4. 浮水印（Logo / 文字）
            item {
                ActionCard(
                    title = "4. 浮水印（Logo / 文字）",
                    subtitle = "可選 Logo 與文字浮水印，支援字體大小與透明度",
                    enabled = canRun
                ) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = "Watermark text") },
                        singleLine = true,
                        enabled = !state.running,
                        value = watermarkText,
                        onValueChange = { watermarkText = it },
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        style = MaterialTheme.typography.bodySmall,
                        text = "Logo: ${state.logoUri?.toString() ?: "None"}"
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            enabled = !state.running,
                            onClick = { pickLogoLauncher.launch(arrayOf("image/*")) }
                        ) { Text(text = "Pick Logo") }

                        TextButton(
                            enabled = !state.running && state.logoUri != null,
                            onClick = { onLogoSelect(null) }
                        ) { Text(text = "Clear") }
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canRun,
                        onClick = { onWatermarkClick(watermarkText) }
                    ) { Text(text = "Run Watermark") }
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    name = "Light Mode"
)
@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
fun HomeScreenPreview() {
    AlexMedia3PipelineComposeTheme {
        HomeScreen(
            state = HomeViewModel.UiState()
        )
    }
}

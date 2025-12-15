package com.alex.yang.media3pipelinecompose.data.engine.util

import android.content.Context
import android.graphics.BitmapFactory
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.effect.TextOverlay
import androidx.media3.effect.TextureOverlay
import androidx.media3.transformer.Effects
import java.io.File
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
@UnstableApi

class WatermarkEffectsFactory @Inject constructor(
    private val context: Context,
    private val metadataReader: VideoMetadataReader
) {
    /**
     * @param logoWidthRatio Logo 寬度佔影片寬度比例。例：0.2f = 20%
     */
    fun create(
        inputVideo: File,
        logo: File?,
        text: String?,
        logoAlpha: Float = 0.85f,
        textAlpha: Float = 0.9f,
        textSizeSp: Int = 18,
        logoWidthRatio: Float = 0.2f
    ): Effects {
        val overlays = buildList {
            buildLogoOverlay(inputVideo, logo, logoAlpha, logoWidthRatio)?.let(::add)
            buildTextOverlay(text, textSizeSp, textAlpha)?.let(::add)
        }

        return Effects(
            emptyList(),
            if (overlays.isEmpty()) emptyList() else listOf(OverlayEffect(overlays))
        )
    }

    private fun buildLogoOverlay(
        inputVideo: File,
        logo: File?,
        alpha: Float,
        widthRatio: Float
    ): TextureOverlay? {
        if (logo == null || !logo.exists()) return null

        val videoWidth = metadataReader.readSize(inputVideo)?.width ?: return null
        val bitmap = BitmapFactory.decodeFile(logo.absolutePath) ?: return null

        val targetWidth = (videoWidth * widthRatio).toInt().coerceAtLeast(1)
        val scaled = BitmapScaler.scaleToWidthKeepAspect(bitmap, targetWidth)

        val settings = StaticOverlaySettings.Builder()
            .setAlphaScale(alpha.coerceIn(0f, 1f))
            .build()

        return BitmapOverlay.createStaticBitmapOverlay(scaled, settings)
    }

    private fun buildTextOverlay(
        text: String?,
        textSizeSp: Int,
        alpha: Float
    ): TextureOverlay? {
        if (text.isNullOrBlank()) return null

        val settings = StaticOverlaySettings.Builder()
            .setAlphaScale(alpha.coerceIn(0f, 1f))
            .build()

        return TextOverlay.createStaticTextOverlay(
            buildWatermarkText(text, textSizeSp),
            settings
        )
    }

    private fun buildWatermarkText(text: String, textSizeSp: Int): SpannableString {
        val spannable = SpannableString(text)

        val px = (textSizeSp * context.resources.displayMetrics.scaledDensity).toInt()

        spannable.setSpan(
            AbsoluteSizeSpan(px),
            0,
            spannable.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return spannable
    }
}
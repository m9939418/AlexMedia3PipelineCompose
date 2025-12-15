package com.alex.yang.media3pipelinecompose.data.engine.util

import android.graphics.Bitmap
import androidx.core.graphics.scale
import kotlin.math.roundToInt

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
object BitmapScaler {
    /**
     * 若 targetWidth <= 0 或原圖 width <= 0，直接回傳原圖。
     */
    fun scaleToWidthKeepAspect(src: Bitmap, targetWidth: Int): Bitmap {
        val srcWidth = src.width
        val srcHeight = src.height

        if (targetWidth <= 0 || srcWidth <= 0 || srcHeight <= 0 || srcWidth == targetWidth) {
            return src
        }

        val scale = targetWidth.toFloat() / srcWidth
        val targetHeight = (srcHeight * scale)
            .roundToInt()
            .coerceAtLeast(1)

        return src.scale(targetWidth, targetHeight)
    }
}
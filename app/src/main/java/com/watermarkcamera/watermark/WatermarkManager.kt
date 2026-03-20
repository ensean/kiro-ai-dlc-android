package com.watermarkcamera.watermark

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.watermarkcamera.data.model.WatermarkConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatermarkManager @Inject constructor() {

    fun applyWatermark(photo: Bitmap, config: WatermarkConfig): Bitmap {
        val result = photo.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(result)
        val dynamicTextSize = photo.width / 50f

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.textColor
            textSize = dynamicTextSize
            setShadowLayer(2f, 1f, 1f, android.graphics.Color.BLACK)
        }

        val bgPaint = Paint().apply {
            color = config.backgroundColor
        }

        val lines = buildWatermarkLines(config)
        if (lines.isEmpty()) return result

        val lineHeight = dynamicTextSize * 1.4f
        val margin = photo.width / 40f
        val padding = dynamicTextSize * 0.4f

        // Calculate background rect
        val maxTextWidth = lines.maxOf { textPaint.measureText(it) }
        val totalHeight = lines.size * lineHeight + padding * 2
        val bgRect = RectF(
            margin - padding,
            photo.height - margin - totalHeight,
            margin + maxTextWidth + padding,
            photo.height - margin + padding
        )

        // Draw background
        canvas.drawRoundRect(bgRect, padding, padding, bgPaint)

        // Draw text lines
        lines.forEachIndexed { index, line ->
            val y = photo.height - margin - (lines.size - 1 - index) * lineHeight
            canvas.drawText(line, margin, y, textPaint)
        }

        return result
    }

    fun buildWatermarkLines(config: WatermarkConfig): List<String> {
        val lines = mutableListOf<String>()
        lines.add(config.timestamp)
        config.location?.let { if (it.isNotBlank()) lines.add(it) }
        config.customText?.let { if (it.isNotBlank()) lines.add(it) }
        return lines
    }
}

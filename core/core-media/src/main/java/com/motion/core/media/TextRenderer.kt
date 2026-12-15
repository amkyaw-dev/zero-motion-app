package com.motion.core.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.motion.core.model.TextLayer
import com.motion.core.model.TextAlign
import kotlin.math.ceil

/**
 * Renders a [TextLayer] into a bitmap so it can be uploaded as a GL texture.
 */
class TextRenderer(
    private val fontManager: FontManager = FontManager(),
) {

    fun render(layer: TextLayer, densityScale: Float = 1f): Bitmap {
        val fontSize = layer.fontSize * densityScale
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            typeface = fontManager.typeface(layer.fontFamily, layer.fontWeight)
            letterSpacing = layer.letterSpacing
            color = layer.fillColor.toInt()
        }

        val maxWidth = 1200f * densityScale
        val text = layer.text.ifEmpty { " " }
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, maxWidth.toInt())
            .setAlignment(alignment(layer.textAlign))
            .setLineSpacing(layer.lineHeight, 1f)
            .build()

        val width = ceil(layout.width.toFloat()).toInt() + 2
        val height = ceil(layout.height.toFloat()).toInt() + 2
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(1f, 1f)

        if (layer.strokeWidth > 0f) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = layer.strokeWidth * densityScale
            paint.color = layer.strokeColor.toInt()
            layout.draw(canvas)
            paint.style = Paint.Style.FILL
            paint.color = layer.fillColor.toInt()
        }
        layout.draw(canvas)
        return bitmap
    }

    private fun alignment(align: TextAlign): Layout.Alignment = when (align) {
        TextAlign.Left -> Layout.Alignment.ALIGN_NORMAL
        TextAlign.Center -> Layout.Alignment.ALIGN_CENTER
        TextAlign.Right -> Layout.Alignment.ALIGN_OPPOSITE
    }
}

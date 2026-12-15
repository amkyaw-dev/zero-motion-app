package com.motion.core.engine.subtitle

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleStyle
import kotlin.math.ceil
import kotlin.math.max

/**
 * Renders a [SubtitleCue] into an ARGB [Bitmap] honouring the track [SubtitleStyle]:
 * fill colour, outline, drop shadow and background box.
 */
class SubtitleBitmapFactory {

    data class Result(
        val bitmap: Bitmap,
        val contentWidth: Int,
        val contentHeight: Int,
        val fontSizePx: Float,
    )

    fun create(
        cue: SubtitleCue,
        style: SubtitleStyle,
        maxWidthPx: Float,
        scaleFactor: Float = 1f,
    ): Result {
        val fontSizePx = (cue.styleOverride.fontSize ?: style.fontSize) * scaleFactor
        val outlinePx = style.outlineWidth * scaleFactor
        val shadowPx = style.shadowBlur * scaleFactor
        val bgPadding = 8 * scaleFactor

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSizePx
            if (style.fontFamily != "sans-serif") {
                typeface = Typeface.create(style.fontFamily, style.effectiveWeight)
            } else {
                typeface = Typeface.create(Typeface.DEFAULT, style.effectiveWeight)
            }
            letterSpacing = 0f
            textAlign = Paint.Align.LEFT
        }

        // Build a StaticLayout to get pixel-accurate wrapping.
        val text = cue.lines.joinToString("\n")
        val staticLayout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, maxWidthPx.toInt())
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(style.lineSpacing * fontSizePx - fontSizePx, 1f)
            .setIncludePad(false)
            .build()

        val contentWidth = max(staticLayout.width.toFloat(), fontSizePx).let(::ceil).toInt()
        val contentHeight = max(staticLayout.height.toFloat(), fontSizePx).let(::ceil).toInt()

        val padX = (bgPadding + outlinePx + shadowPx).toInt()
        val padBottom = (bgPadding + outlinePx + shadowPx).toInt()
        val padTop = (bgPadding + outlinePx).toInt()
        val bitmap = Bitmap.createBitmap(
            contentWidth + padX * 2,
            contentHeight + padTop + padBottom,
            Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(bitmap)

        if (style.backgroundEnabled) {
            canvas.drawRect(
                0f,
                0f,
                bitmap.width.toFloat(),
                bitmap.height.toFloat(),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = style.backgroundColor.toAndroidColor()
                },
            )
        }

        val textLeft = padX.toFloat()
        val textTop = padTop.toFloat()

        // Shadow layer (drawn behind everything).
        if (style.shadowBlur > 0f) {
            paint.setShadowLayer(
                shadowPx,
                style.shadowOffsetX * scaleFactor,
                style.shadowOffsetY * scaleFactor,
                style.shadowColor.toAndroidColor(),
            )
        } else {
            paint.clearShadowLayer()
        }

        // Outline is a thick stroke under the fill.
        if (outlinePx > 0f) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = outlinePx * 2f
            paint.color = style.outlineColor.toAndroidColor()
            canvas.save()
            canvas.translate(textLeft, textTop)
            staticLayout.draw(canvas)
            canvas.restore()
        }

        // Fill.
        paint.style = Paint.Style.FILL
        paint.color = (cue.styleOverride.fillColor ?: style.fillColor).toAndroidColor()
        canvas.save()
        canvas.translate(textLeft, textTop)
        staticLayout.draw(canvas)
        canvas.restore()

        return Result(
            bitmap = bitmap,
            contentWidth = bitmap.width,
            contentHeight = bitmap.height,
            fontSizePx = fontSizePx,
        )
    }
}

internal fun Long.toAndroidColor(): Int = toInt()
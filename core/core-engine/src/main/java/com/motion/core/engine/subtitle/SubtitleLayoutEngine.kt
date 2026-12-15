package com.motion.core.engine.subtitle

import com.motion.core.model.SubtitleAnchor
import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleStyle

/**
 * Measures text and turns a cue + style into a positioned pixel box on the
 * composition canvas. Text measurement is delegated to an optional [TextMeasurer]
 * (the Android renderer supplies one backed by Paint); a heuristic estimator is
 * used when none is provided.
 */
class SubtitleLayoutEngine(
    private val measurer: TextMeasurer = EstimatedTextMeasurer,
) {

    data class Layout(
        val lines: List<LaidOutLine>,
        val box: SubtitleBox,
        val fontSize: Float,
        val anchor: SubtitleAnchor,
    )

    data class LaidOutLine(val text: String, val yOffset: Float, val width: Float)
    data class SubtitleBox(val x: Float, val y: Float, val width: Float, val height: Float)

    fun layout(cue: SubtitleCue, style: SubtitleStyle, canvasWidth: Float, canvasHeight: Float): Layout {
        val fontSize = cue.styleOverride.fontSize ?: style.fontSize
        val maxBoxWidth = canvasWidth * 0.88f

        val rawLines = cue.lines.flatMap { line ->
            wrap(line, maxBoxWidth, fontSize)
        }.ifEmpty { listOf("") }

        val lineHeight = fontSize * style.lineSpacing
        val boxWidth = rawLines.maxOf { measure(it, fontSize) }
        val boxHeight = lineHeight * rawLines.size
        val anchor = style.anchor

        val left = computeLeft(anchor, boxWidth, canvasWidth, style)
        val top = computeTop(anchor, boxHeight, canvasHeight, style)

        val positioned = rawLines.mapIndexed { index, text ->
            LaidOutLine(
                text = text,
                yOffset = top + index * lineHeight,
                width = measure(text, fontSize),
            )
        }

        return Layout(
            lines = positioned,
            box = SubtitleBox(left, top, boxWidth, boxHeight),
            fontSize = fontSize,
            anchor = anchor,
        )
    }

    /**
     * Word-wraps [text] to fit [maxWidth] using the measurer. Long unbreakable
     * words are truncated to a single character to guarantee progress.
     */
    fun wrap(text: String, maxWidth: Float, fontSize: Float): List<String> {
        val words = text.trim().split(Regex("""\s+"""))
        if (words.isEmpty()) return listOf("")

        val lines = mutableListOf<String>()
        var current = StringBuilder()
        fun flush() {
            if (current.isNotEmpty()) {
                lines += current.toString()
                current = StringBuilder()
            }
        }

        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (measure(candidate, fontSize) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                flush()
                if (word.length <= 1 || measure(word, fontSize) <= maxWidth) {
                    current = StringBuilder(word)
                } else {
                    // Break a long unbreakable token into visual chunks.
                    val chunked = chunkWord(word, maxWidth, fontSize)
                    chunked.forEachIndexed { index, chunk ->
                        if (index == chunked.lastIndex) current = StringBuilder(chunk)
                        else lines += chunk
                    }
                }
            }
        }
        flush()
        return lines
    }

    private fun chunkWord(word: String, maxWidth: Float, fontSize: Float): List<String> {
        val chunks = mutableListOf<String>()
        var builder = StringBuilder()
        word.forEach { char ->
            val candidate = builder.toString() + char
            if (measure(candidate, fontSize) <= maxWidth) {
                builder.append(char)
            } else {
                if (builder.isNotEmpty()) chunks += builder.toString()
                builder = StringBuilder(char.toString())
            }
        }
        if (builder.isNotEmpty()) chunks += builder.toString()
        return chunks
    }

    fun measure(text: String, fontSize: Float): Float = measurer.measure(text, fontSize)

    private fun computeLeft(anchor: SubtitleAnchor, boxWidth: Float, canvasWidth: Float, style: SubtitleStyle): Float {
        val margin = style.marginBottomPx // horizontal margin proxy
        return when (anchor.column) {
            0 -> margin
            1 -> (canvasWidth - boxWidth) / 2f
            else -> canvasWidth - boxWidth - margin
        }
    }

    private fun computeTop(anchor: SubtitleAnchor, boxHeight: Float, canvasHeight: Float, style: SubtitleStyle): Float {
        val margin = style.marginBottomPx
        return when (anchor.row) {
            0 -> margin
            1 -> (canvasHeight - boxHeight) / 2f
            else -> canvasHeight - boxHeight - margin
        }
    }
}

/**
 * Supplies real text width measurements.
 */
fun interface TextMeasurer {
    fun measure(text: String, fontSize: Float): Float
}

/**
 * Cheap estimator: average glyph width of roughly 0.55em.
 */
object EstimatedTextMeasurer : TextMeasurer {
    private val wideChars = Regex("""[^\x00-\x7F]""")
    override fun measure(text: String, fontSize: Float): Float {
        val wide = wideChars.findAll(text).count()
        val narrow = text.length - wide
        return (narrow * 0.55f + wide * 1.0f) * fontSize
    }
}
package com.motion.core.subtitle.parser

import com.motion.core.model.CueStyleOverride
import com.motion.core.model.SubtitleAnchor
import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleStyle
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.timecode.FpsTimecodeConverter

/**
 * SubStation Alpha (.ass/.ssa) parser — the [Events] sections only; layout
 * geometry such as `\pos(...)` tags is preserved as raw inline text.
 *
 * ASS stores colors as `&HAABBGGRR` and anchors with the numpad idiom
 * (1 = bottom-left … 9 = top-right).
 */
class AssParser : SubtitleParser {

    override val format: SubtitleFormat get() = SubtitleFormat.ASS

    override fun parse(content: String): SubtitleTrack {
        if (content.isBlank()) throw ParserException("The .ass file is empty")

        val lines = content.replace("\r\n", "\n").replace('\r', '\n').split('\n')

        var style = SubtitleStyle()
        var cues = emptyList<SubtitleCue>()

        var i = 0
        while (i < lines.size) {
            val trimmed = lines[i].trim()
            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                val section = trimmed.removePrefix("[").removeSuffix("]").trim()
                when (section.lowercase()) {
                    "v4+ styles", "v4 styles" -> {
                        val parsed = parseStyles(lines, i + 1)
                        if (parsed != null) style = parsed
                    }
                    "events" -> {
                        cues = parseEvents(lines, i + 1)
                    }
                }
            }
            i++
        }

        if (cues.isEmpty()) {
            throw ParserException("No Dialogue cues found in .ass content")
        }
        return SubtitleTrack(style = style, format = SubtitleFormat.ASS, cues = cues)
    }

    private fun parseStyles(lines: List<String>, startIndex: Int): SubtitleStyle? {
        var format = emptyList<String>()
        for (k in startIndex until lines.size) {
            val line = lines[k].trim()
            if (line.startsWith("[")) break
            val lower = line.lowercase()
            if (lower.startsWith("format:")) {
                format = parseCsv(line.substringAfter(':')).map { it.trim() }
            } else if (lower.startsWith("style:")) {
                val fields = parseCsv(line.substringAfter(':')).map { it.trim() }
                if (fields.isEmpty() || format.isEmpty()) continue
                val values = format.zip(fields).toMap()

                return SubtitleStyle(
                    fontFamily = values["fontname"] ?: "sans-serif",
                    fontSize = values["fontsize"]?.toFloatOrNull() ?: 48f,
                    fillColor = values["primarycolour"]?.let(::assColor) ?: 0xFFFFFFFF,
                    outlineColor = values["outlinecolour"]?.let(::assColor) ?: 0xFF000000,
                    shadowColor = values["backcolour"]?.let(::assColor) ?: 0xFF000000,
                    outlineWidth = values["outline"]?.toFloatOrNull() ?: 2f,
                    shadowBlur = values["shadow"]?.toFloatOrNull() ?: 4f,
                    bold = values["bold"] == "1" || values["bold"] == "-1",
                    italic = values["italic"] == "1" || values["italic"] == "-1",
                    anchor = assAlignment(values["alignment"]?.toIntOrNull()),
                    marginBottomPx = values["marginv"]?.toFloatOrNull() ?: 48f,
                )
            }
        }
        return null
    }

    private fun parseEvents(
        lines: List<String>,
        startIndex: Int,
    ): List<SubtitleCue> {
        var format = emptyList<String>()
        val cues = mutableListOf<SubtitleCue>()

        for (k in startIndex until lines.size) {
            val line = lines[k].trim()
            if (line.startsWith("[")) break
            val lower = line.lowercase()
            if (lower.startsWith("format:")) {
                format = parseCsv(line.substringAfter(':')).map { it.trim() }
                continue
            }
            if (lower.startsWith("dialogue:") || lower.startsWith("comment:")) {
                if (lower.startsWith("comment:")) continue
                if (format.isEmpty()) continue

                val fields = parseCsvKeepCommas(line.substringAfter(':').trim())
                val values = format.zip(fields).toMap()

                val startMs = values["start"]?.let(::parseAssTimecode) ?: continue
                val endMs = values["end"]?.let(::parseAssTimecode) ?: continue
                val text = values["text"]?.trim() ?: continue
                val styleName = values["style"] ?: ""

                // Decode ASS override tags we understand; keep layout commands.
                val cleaned = text
                    .replace(OverrideTag, "")
                    .replace("\\N", "\n").replace("\\n", "\n")

                cues += SubtitleCue(
                    id = SubtitleCue.newId(),
                    startMs = startMs,
                    endMs = endMs,
                    lines = cleaned.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
                        .ifEmpty { listOf("") },
                    styleOverride = CueStyleOverride(
                        bold = containsOverride(text, "b1"),
                        italic = containsOverride(text, "i1"),
                    ),
                    tag = styleName.takeIf { it.isNotBlank() && it != "Default" },
                )
            }
        }
        return cues
    }

    /**
     * Splits an ASS line on commas. ASS `Text` field is unquoted and may
     * contain commas, so the split stops at the (known) 9th field boundary
     * is unreliable; instead we keep every comma after the 9 fields joined.
     */
    private fun parseCsvKeepCommas(line: String): List<String> {
        val parts = line.split(',')
        if (parts.size <= 9) return parts.map { it.trim() }
        val head = parts.take(9)
        val tail = parts.drop(9).joinToString(",")
        return (head + tail).map { it.trim() }
    }

    private fun parseCsv(line: String): List<String> = line.split(',')

    private fun assAlignment(alignment: Int?): SubtitleAnchor = when (alignment) {
        1 -> SubtitleAnchor.BottomLeft
        2 -> SubtitleAnchor.BottomCenter
        3 -> SubtitleAnchor.BottomRight
        4 -> SubtitleAnchor.MiddleLeft
        5 -> SubtitleAnchor.MiddleCenter
        6 -> SubtitleAnchor.MiddleRight
        7 -> SubtitleAnchor.TopLeft
        8 -> SubtitleAnchor.TopCenter
        9 -> SubtitleAnchor.TopRight
        else -> SubtitleAnchor.BottomCenter
    }

    /**
     * `&HAABBGGRR` / `&HBBGGRR` -> ARGB [Long]. ASS omits alpha for legacy
     * files, where the top byte is ignored.
     */
    private fun assColor(raw: String): Long {
        val hex = raw.trim().removePrefix("&H").removePrefix("&h").removeSuffix("&")
        val is8Digit = hex.length >= 8
        val normalized = hex.padStart(8, '0')
        // ASS stores alpha inverted-opaque: 0x00 = opaque, 0xFF = invisible.
        val alpha = if (is8Digit) (0xFFL - normalized.take(2).toLong(16)) else 0xFFL
        val bb = normalized.substring(2, 4).toLong(16)
        val gg = normalized.substring(4, 6).toLong(16)
        val rr = normalized.substring(6, 8).toLong(16)
        return (alpha shl 24) or (rr shl 16) or (gg shl 8) or bb
    }

    private fun parseAssTimecode(timecode: String): Long =
        FpsTimecodeConverter(24f).fromAssTimecode(timecode)

    private fun containsOverride(text: String, tag: String): Boolean =
        text.contains("\\$tag", ignoreCase = true)

    private companion object {
        /** Matches `\pos(x,y)`, `\fad(...)`, `\t(...)` and the like. */
        val OverrideTag: Regex =
            Regex("""\\[a-zA-Z]+(?:\([^)]*\))?""")
    }
}
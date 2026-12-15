package com.motion.core.subtitle.parser

import com.motion.core.model.CueStyleOverride
import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.timecode.TimecodeParser

/**
 * WebVTT (.vtt) parser.
 *
 * Handles the `WEBVTT` header, `NOTE` blocks, `STYLE` blocks, optional cue
 * identifiers, cue settings (`align:`, `position:`, ...) and `<v Voice>` labels.
 * Inline tags are preserved so the renderer can honour `<b>/<i>/<u>`.
 */
class VttParser : SubtitleParser {

    override val format: SubtitleFormat get() = SubtitleFormat.VTT

    override fun parse(content: String): SubtitleTrack {
        val normalized = content.replace("\r\n", "\n").replace('\r', '\n')

        val lines = normalized.split('\n')
        var i = 0

        // Header must begin with "WEBVTT". Tolerate leading blank lines.
        var headerFound = false
        while (i < lines.size && lines[i].isBlank()) i++
        if (i < lines.size && lines[i].trim().startsWith("WEBVTT")) {
            headerFound = true
            i++
        }

        val cues = mutableListOf<SubtitleCue>()

        while (i < lines.size) {
            val line = lines[i].trim()
            when {
                line.isEmpty() -> i++
                line.startsWith("NOTE") || line.startsWith("#") -> {
                    // Skip note/comment until a blank line.
                    while (i < lines.size && lines[i].isNotBlank()) i++
                }
                line.startsWith("STYLE") || line.startsWith("REGION") -> {
                    while (i < lines.size && lines[i].isNotBlank()) i++
                }
                line.contains("-->") -> {
                    val cue = parseCue(lines, i)
                    cues += cue.cue
                    i = cue.nextIndex
                }
                else -> {
                    // Could be a cue identifier preceding the timing line.
                    if (i + 1 < lines.size && lines[i + 1].trim().contains("-->")) {
                        i++
                    } else {
                        // Unknown junk; skip.
                        i++
                    }
                }
            }
        }

        if (!headerFound) {
            throw ParserException("Not a WebVTT file (missing WEBVTT header)")
        }
        if (cues.isEmpty()) {
            throw ParserException("No subtitle cues found in WebVTT content")
        }
        return SubtitleTrack(cues = cues)
    }

    private data class ParsedCue(val cue: SubtitleCue, val nextIndex: Int)

    private fun parseCue(lines: List<String>, timingIndex: Int): ParsedCue {
        val timing = lines[timingIndex].trim()
        val parts = timing.split("-->", limit = 2)
        val startMs = parts.getOrNull(0)?.let(TimecodeParser::parse)
            ?: throw ParserException("Invalid start time on WebVTT timing line", timingIndex + 1)
        val endSegment = parts.getOrNull(1)?.trim().orEmpty()
        // Cue settings follow the end timestamp on the same line.
        val endToken = endSegment.substringBefore(' ')
        val endPrefix = endToken.substringBefore('\t')
        val endMs = TimecodeParser.parse(endPrefix.trim())
            ?: throw ParserException("Invalid end time on WebVTT timing line", timingIndex + 1)

        if (endMs < startMs) {
            throw ParserException("WebVTT cue ends before it starts", timingIndex + 1)
        }

        var endIndex = timingIndex + 1
        val textLines = mutableListOf<String>()
        var voiceLabel: String? = null
        while (endIndex < lines.size && lines[endIndex].isNotBlank()) {
            val text = lines[endIndex].trim()
            val voice = VOICE_TAG.find(text)
            if (voice != null && voiceLabel == null) {
                voiceLabel = voice.groupValues[1].trim()
            }
            textLines += text
            endIndex++
        }

        return ParsedCue(
            cue = SubtitleCue(
                id = SubtitleCue.newId(),
                startMs = startMs,
                endMs = endMs,
                lines = textLines.ifEmpty { listOf("") },
                styleOverride = CueStyleOverride(italic = containItalics(textLines)),
                tag = voiceLabel,
            ),
            nextIndex = endIndex,
        )
    }

    private fun containItalics(lines: List<String>): Boolean =
        lines.any { Regex("""<i[ >]|</i>""").containsMatchIn(it) }

    private companion object {
        val VOICE_TAG = Regex("""<v[^>]*>\s*([^<]*)</v>""")
    }
}
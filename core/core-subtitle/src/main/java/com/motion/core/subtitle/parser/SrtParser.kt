package com.motion.core.subtitle.parser

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.timecode.TimecodeParser

/**
 * SubRip (.srt) parser.
 *
 * A block is: optional numeric index, a `-->` timing line, then one or more
 * text lines. Blocks are separated by one or more blank lines. Inline HTML
 * tags (`<i>`, `<b>`, `<font ...>`) are preserved as text.
 */
class SrtParser : SubtitleParser {

    override val format: SubtitleFormat get() = SubtitleFormat.SRT

    override fun parse(content: String): SubtitleTrack {
        if (content.isBlank()) {
            throw ParserException("The .srt file is empty")
        }

        val cues = mutableListOf<SubtitleCue>()
        val normalized = content.replace("\r\n", "\n").replace('\r', '\n')

        var lineNumber = 0
        var i = 0
        val lines = normalized.split('\n')
        while (i < lines.size) {
            val blockStart = i
            val blockLines = mutableListOf<String>()
            while (i < lines.size && lines[i].isNotBlank()) {
                blockLines += lines[i]
                i++
            }
            // skip blank line(s)
            while (i < lines.size && lines[i].isBlank()) i++

            val block = blockLines.map { it.trim() }.filter { it.isNotEmpty() }
            if (block.isEmpty()) continue

            val cue = parseBlock(block, blockStart + 1)
            if (cue != null) cues += cue else lineNumber = blockStart + 1
        }

        if (cues.isEmpty()) {
            throw ParserException(
                "No valid subtitle cues found",
                lineNumber.takeIf { it > 0 },
            )
        }
        return SubtitleTrack(cues = cues)
    }

    private fun parseBlock(block: List<String>, blockStartLine: Int): SubtitleCue? {
        // Locate the timing line: the line containing "-->"
        val timingIndex = block.indexOfFirst { it.contains("-->") }
        if (timingIndex == -1) return null

        val timing = block[timingIndex]
        val pieces = timing.split("-->", limit = 2)
        if (pieces.size != 2) {
            throw ParserException("Cannot read timing line: \"$timing\"", blockStartLine + timingIndex)
        }

        val startMs = extractTimecode(pieces[0])
            ?: throw ParserException("Invalid start time \"${pieces[0].trim()}\"", blockStartLine + timingIndex)
        val endMs = extractTimecode(pieces[1])
            ?: throw ParserException("Invalid end time \"${pieces[1].trim()}\"", blockStartLine + timingIndex)

        if (endMs < startMs) {
            throw ParserException(
                "End time is before start time (${pieces[0].trim()} -> ${pieces[1].trim()})",
                blockStartLine + timingIndex,
            )
        }

        // Text is everything after the timing line; coordinates in SRT (rare but
        // valid) are dropped.
        val textLines = block.drop(timingIndex + 1).mapNotNull { line ->
            val cleaned = line.replace(POSITION_TAG, "").trim()
            cleaned.ifEmpty { null }
        }

        if (textLines.isEmpty()) {
            throw ParserException("Cue has no text", blockStartLine + timingIndex + 1)
        }

        return SubtitleCue(
            id = SubtitleCue.newId(),
            startMs = startMs,
            endMs = endMs,
            lines = textLines,
        )
    }

    /**
     * Finds the first `HH:MM:SS,mmm` / `HH:MM:SS.mmm` on a line, tolerating
     * trailing SRT coordinates such as `X1:100 X2:200`.
     */
    private fun extractTimecode(input: String): Long? {
        val match = TIMECODE.find(input) ?: return null
        return TimecodeParser.parse(match.value.trim())
    }

    private companion object {
        val TIMECODE = Regex("""\d{1,2}:\d{1,2}:\d{1,2}[,.]\d{1,3}""")
        val POSITION_TAG = Regex("""\{\\[XY]\d+\}""")
    }
}
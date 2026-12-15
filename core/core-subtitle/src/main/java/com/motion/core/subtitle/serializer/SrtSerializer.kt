package com.motion.core.subtitle.serializer

import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.timecode.TimecodeFormatter

/**
 * SubRip serializer. Multi-line cues are written as consecutive text lines
 * inside one numbered block; blocks are separated by a blank line.
 */
class SrtSerializer : SubtitleSerializer {

    override val format: SubtitleFormat get() = SubtitleFormat.SRT

    override fun serialize(track: SubtitleTrack): String {
        val sb = StringBuilder()
        track.sortedCues.forEachIndexed { index, cue ->
            sb.append(index + 1).append('\n')
            sb.append(TimecodeFormatter.format(cue.startMs, TimecodeFormatter.Format.SRT)).append(" --> ")
            sb.append(TimecodeFormatter.format(cue.endMs, TimecodeFormatter.Format.SRT)).append('\n')
            cue.lines.forEach { line -> sb.append(stripTags(line)).append('\n') }
            sb.append('\n')
        }
        return sb.toString().trimEnd('\n')
    }

    private fun stripTags(line: String): String =
        line.replace(Regex("""<[^>]+>"""), "").trim()
}
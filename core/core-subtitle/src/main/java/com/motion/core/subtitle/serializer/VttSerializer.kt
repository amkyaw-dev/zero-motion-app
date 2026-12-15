package com.motion.core.subtitle.serializer

import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.timecode.TimecodeFormatter

/**
 * WebVTT serializer. Emits the `WEBVTT` header followed by an optional
 * `STYLE` block (from the track style) and one cue block per cue.
 */
class VttSerializer : SubtitleSerializer {

    override val format: SubtitleFormat get() = SubtitleFormat.VTT

    override fun serialize(track: SubtitleTrack): String {
        val sb = StringBuilder("WEBVTT\n\n")
        appendStyle(sb, track)
        val timecode = TimecodeFormatter.Format.VTT
        track.sortedCues.forEachIndexed { index, cue ->
            sb.append("cue-").append(index + 1).append('\n')
            sb.append(TimecodeFormatter.format(cue.startMs, timecode)).append(" --> ")
            sb.append(TimecodeFormatter.format(cue.endMs, timecode)).append('\n')
            cue.lines.forEach { line -> sb.append(line.trim()).append('\n') }
            sb.append('\n')
        }
        return sb.toString().trimEnd('\n') + '\n'
    }

    private fun appendStyle(sb: StringBuilder, track: SubtitleTrack) {
        val style = track.style
        sb.append("STYLE\n")
        sb.append("::cue {\n")
        sb.append("  font-family: ").append(style.fontFamily).append(";\n")
        sb.append("  font-size: ").append(style.fontSize).append("px;\n")
        sb.append("  color: ").append(rgba(style.fillColor)).append(";\n")
        if (style.outlineWidth > 0f) {
            sb.append("  text-shadow: 0 0 ")
                .append(style.outlineWidth).append("px rgba(0,0,0,0.5);\n")
        }
        sb.append("}\n\n")
    }

    private fun rgba(color: Long): String {
        val a = ((color shr 24) and 0xFF) / 255f
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return String.format("rgba(%d, %d, %d, %.2f)", r, g, b, a)
    }
}
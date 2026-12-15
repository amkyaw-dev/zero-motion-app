package com.motion.core.subtitle.operations

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleTrack

/**
 * Applies a global time offset to every cue.
 *
 * @param offsetMs positive delays all cues, negative brings them earlier.
 *                 Negative results are clamped to 0 so no cue leaves the
 *                 timeline head.
 */
object TimeShiftOperation {

    data class Result(val track: SubtitleTrack, val clampedCues: Int)

    fun apply(track: SubtitleTrack, offsetMs: Long): Result {
        var clamped = 0
        val shifted = track.cues.map { cue ->
            val start = cue.startMs + offsetMs
            val end = cue.endMs + offsetMs
            if (start < 0) clamped++
            SubtitleCue(
                id = cue.id,
                startMs = start.coerceAtLeast(0),
                endMs = end.coerceAtLeast(0),
                lines = cue.lines,
                styleOverride = cue.styleOverride,
                tag = cue.tag,
            )
        }
        return Result(SubtitleEditor.replaceAll(track, shifted), clamped)
    }
}
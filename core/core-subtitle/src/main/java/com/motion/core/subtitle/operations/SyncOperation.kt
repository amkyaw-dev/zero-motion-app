package com.motion.core.subtitle.operations

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleTrack

/**
 * Re-aligns cues against a set of audio markers.
 *
 * A [Marker] says "content that currently sits at [sourceMs] actually belongs
 * at [targetMs]". The drift is interpolated piecewise-linearly between the
 * surrounding markers so the middle of the timeline gets the nicest correction.
 */
object SyncOperation {

    data class Marker(val sourceMs: Long, val targetMs: Long) {
        val driftMs: Long get() = targetMs - sourceMs
    }

    fun apply(track: SubtitleTrack, markers: List<Marker>): SubtitleTrack {
        if (markers.isEmpty()) return track
        val sorted = markers.sortedBy { it.sourceMs }

        val shifted = track.cues.map { cue ->
            val newStart = (cue.startMs + driftAt(sorted, cue.startMs)).coerceAtLeast(0)
            val rawEnd = cue.endMs + driftAt(sorted, cue.endMs)
            val newEnd = rawEnd.coerceAtLeast(newStart)
            if (newStart == cue.startMs && newEnd == cue.endMs) cue
            else cue.copy(startMs = newStart, endMs = newEnd)
        }
        return SubtitleEditor.replaceAll(track, shifted)
    }

    /**
     * Interpolated drift (ms) at time [t].
     */
    fun driftAt(markers: List<Marker>, t: Long): Long {
        if (markers.isEmpty()) return 0L

        val first = markers.first()
        if (t <= first.sourceMs) return first.driftMs

        val last = markers.last()
        if (t >= last.sourceMs) return last.driftMs

        for (i in 0 until markers.size - 1) {
            val a = markers[i]
            val b = markers[i + 1]
            if (t in a.sourceMs..b.sourceMs) {
                val span = (b.sourceMs - a.sourceMs).coerceAtLeast(1)
                val amount = (t - a.sourceMs).toDouble() / span.toDouble()
                return (a.driftMs + (b.driftMs - a.driftMs) * amount).toLong()
            }
        }
        return last.driftMs
    }
}
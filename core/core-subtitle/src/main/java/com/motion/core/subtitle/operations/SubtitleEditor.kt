package com.motion.core.subtitle.operations

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleTrack

/**
 * Low-level, stateless helpers to add, remove and modify cues on a track.
 * Every function returns a new [SubtitleTrack]; cues are re-sorted on output.
 */
object SubtitleEditor {

    fun addCue(track: SubtitleTrack, cue: SubtitleCue): SubtitleTrack =
        track.copy(cues = track.cues + cue, name = track.name)

    fun removeCue(track: SubtitleTrack, cueId: String): SubtitleTrack =
        track.copy(cues = track.cues.filterNot { it.id == cueId })

    fun removeCues(track: SubtitleTrack, cueIds: Set<String>): SubtitleTrack =
        track.copy(cues = track.cues.filterNot { it.id in cueIds })

    fun updateCue(track: SubtitleTrack, cueId: String, transform: (SubtitleCue) -> SubtitleCue): SubtitleTrack =
        track.copy(
            cues = track.cues.map { if (it.id == cueId) transform(it) else it },
        )

    fun replaceAll(track: SubtitleTrack, cues: List<SubtitleCue>): SubtitleTrack =
        track.copy(cues = cues)

    fun clearCues(track: SubtitleTrack): SubtitleTrack = track.copy(cues = emptyList())

    /** Inserts a cue at a sensible position keeping start-time order. */
    fun insertSorted(track: SubtitleTrack, cue: SubtitleCue): SubtitleTrack {
        val expanded = track.cues + cue
        return track.copy(cues = expanded.sortedWith(compareBy({ it.startMs }, { it.endMs })))
    }

    /**
     * Renumbers nothing (SRT index is derived), but guarantees every cue has a
     * unique id and valid timing for storage.
     */
    fun normalize(track: SubtitleTrack): SubtitleTrack {
        val seen = mutableSetOf<String>()
        val cleaned = track.cues.map { cue ->
            val id = if (cue.id.isEmpty() || !seen.add(cue.id)) {
                SubtitleCue.newId().also { seen.add(it) }
            } else {
                cue.id
            }
            val start = cue.startMs.coerceAtLeast(0)
            val end = cue.endMs.coerceAtLeast(start)
            if (start == cue.startMs && end == cue.endMs && id == cue.id) cue
            else cue.copy(id = id, startMs = start, endMs = end)
        }
        return track.copy(cues = cleaned)
    }
}
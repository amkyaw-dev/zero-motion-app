package com.motion.core.subtitle.operations

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleTrack

/**
 * Merges consecutive cues that are too short to read, combining them into one
 * longer cue. Merging only happens when the resulting text is still short
 * enough to be readable and the cues are adjacent in time.
 */
object AutoMergeOperation {

    data class Result(val track: SubtitleTrack, val mergedCount: Int)

    fun apply(track: SubtitleTrack, maxDurationMs: Long = 2000, maxChars: Int = 84): Result {
        val sorted = track.sortedCues
        if (sorted.isEmpty()) return Result(track, 0)

        val merged = mutableListOf<SubtitleCue>()
        var pending: SubtitleCue? = sorted.first()
        var mergeCount = 0

        for (next in sorted.drop(1)) {
            val current = pending ?: next
            val combinedText = (current.lines + next.lines).sumOf { it.length }
            val combinedDuration = next.endMs - current.startMs
            val adjacent = current.endMs >= next.startMs

            if (adjacent && combinedText <= maxChars && combinedDuration <= maxDurationMs) {
                pending = current.copy(
                    id = SubtitleCue.newId(),
                    lines = current.lines + next.lines,
                )
                mergeCount++
            } else {
                merged += current
                pending = next
            }
        }
        pending?.let { merged += it }

        return Result(SubtitleEditor.replaceAll(track, merged), mergeCount)
    }
}
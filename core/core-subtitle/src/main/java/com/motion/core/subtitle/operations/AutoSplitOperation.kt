package com.motion.core.subtitle.operations

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleTrack

/**
 * Splits cues whose text is too long to comfortably read. Long multi-line cues
 * are split at a line boundary (or a word boundary when the text is a single
 * line), and the available time is distributed proportionally to each part.
 */
object AutoSplitOperation {

    data class Result(val track: SubtitleTrack, val splitCount: Int)

    fun apply(track: SubtitleTrack, maxCharsPerCue: Int = 42): Result {
        var splitCount = 0
        val cues = mutableListOf<SubtitleCue>()
        track.cues.forEach { cue ->
            if (cue.lines.sumOf { it.length } <= maxCharsPerCue) {
                cues += cue
                return@forEach
            }
            val parts = splitIntoParts(cue, maxCharsPerCue)
            if (parts.size <= 1) {
                cues += cue
                return@forEach
            }
            splitCount += parts.size - 1
            val duration = cue.endMs - cue.startMs
            val weights = parts.map { part -> part.sumOf { it.length }.coerceAtLeast(1) }
            val totalWeight = weights.sum()
            var cursor = cue.startMs
            parts.forEachIndexed { index, lines ->
                val weight = weights[index]
                val end = if (index == parts.size - 1) {
                    cue.endMs
                } else {
                    cursor + (duration * weight / totalWeight)
                }
                cues += cue.copy(
                    id = SubtitleCue.newId(),
                    startMs = cursor,
                    endMs = end.coerceAtLeast(cursor),
                    lines = lines,
                )
                cursor = cues.last().endMs
            }
        }
        return Result(SubtitleEditor.replaceAll(track, cues), splitCount)
    }

    private fun splitIntoParts(cue: SubtitleCue, maxChars: Int): List<List<String>> {
        if (cue.lines.size > 1) {
            // Prefer splitting between existing lines.
            val mid = (cue.lines.size + 1) / 2
            return listOf(cue.lines.take(mid), cue.lines.drop(mid).filter { it.isNotBlank() })
                .filter { it.isNotEmpty() }
        }
        val text = cue.lines.firstOrNull()?.trim() ?: return emptyList()
        if (text.length <= maxChars) return listOf(listOf(text))

        // Split near the middle on a word boundary.
        val mid = text.length / 2
        val before = text.lastIndexOf(' ', mid)
        val after = text.indexOf(' ', mid)
        val splitAt = when {
            before > mid / 2 -> before
            after != -1 -> after
            else -> mid
        }
        val first = text.substring(0, splitAt).trim()
        val second = text.substring(splitAt).trim()
        return listOf(listOf(first), listOf(second)).filter { it.first().isNotEmpty() }
    }
}
package com.motion.core.subtitle.validation

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleTrack

/**
 * Static analysis of a subtitle track for common timing/text problems.
 *
 * Defaults follow common practice: cues should stay on screen long enough to be
 * read but not so long that they linger after the dialogue ends.
 */
class SubtitleValidator(
    private val minDurationMs: Long = 500,
    private val maxLineLength: Int = 42,
    private val maxGapMs: Long = 3000,
) {

    fun validate(track: SubtitleTrack): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        val sorted = track.sortedCues

        sorted.forEachIndexed { index, cue ->
            validateCue(cue, sorted, index, issues)
        }

        if (sorted.isNotEmpty()) {
            checkOverlaps(sorted, issues)
        }
        return issues
    }

    private fun validateCue(
        cue: SubtitleCue,
        all: List<SubtitleCue>,
        index: Int,
        issues: MutableList<ValidationIssue>,
    ) {
        if (cue.lines.none { it.isNotBlank() }) {
            issues += ValidationIssue(
                ValidationIssue.Severity.Error,
                ValidationIssue.Code.EmptyText,
                "Cue has no text",
                listOf(cue.id),
                cue.startMs,
                cue.endMs,
            )
        }

        val duration = cue.durationMs
        if (duration < minDurationMs) {
            issues += ValidationIssue(
                ValidationIssue.Severity.Warning,
                ValidationIssue.Code.TooShort,
                "Cue is too short (${duration}ms, minimum ${minDurationMs}ms)",
                listOf(cue.id),
                cue.startMs,
                cue.endMs,
            )
        }

        val longestLine = cue.lines.maxOfOrNull { stripTags(it).length } ?: 0
        if (longestLine > maxLineLength) {
            issues += ValidationIssue(
                ValidationIssue.Severity.Info,
                ValidationIssue.Code.TooLongText,
                "Line of ${longestLine} characters may be too long to read",
                listOf(cue.id),
                cue.startMs,
                cue.endMs,
            )
        }

        // Time between the previous cue and this one.
        if (index > 0) {
            val previous = all[index - 1]
            val gap = cue.startMs - previous.endMs
            if (gap > maxGapMs) {
                issues += ValidationIssue(
                    ValidationIssue.Severity.Info,
                    ValidationIssue.Code.GapTooLarge,
                    "Large gap (${gap}ms) before this cue",
                    listOf(cue.id),
                    previous.endMs,
                    cue.startMs,
                )
            }
        }
    }

    private fun checkOverlaps(sorted: List<SubtitleCue>, issues: MutableList<ValidationIssue>) {
        // Compare each cue with the next; with sorted start times only an
        // adjacent overlap is possible for the earliest offending pair.
        for (i in 0 until sorted.size - 1) {
            val current = sorted[i]
            val next = sorted[i + 1]
            if (next.startMs < current.endMs) {
                issues += ValidationIssue(
                    ValidationIssue.Severity.Warning,
                    ValidationIssue.Code.Overlap,
                    "Cues overlap by ${current.endMs - next.startMs}ms",
                    listOf(current.id, next.id),
                    next.startMs,
                    current.endMs,
                )
            }
        }
    }

    private fun stripTags(line: String): String = line.replace(Regex("""<[^>]+>"""), "").trim()
}
package com.motion.core.subtitle.validation

/**
 * A single problem found on a [com.motion.core.model.SubtitleTrack].
 */
data class ValidationIssue(
    val severity: Severity,
    val code: Code,
    val message: String,
    val cueIds: List<String> = emptyList(),
    val startMs: Long? = null,
    val endMs: Long? = null,
) {
    enum class Severity { Info, Warning, Error }

    enum class Code {
        EmptyText,
        TooShort,
        TooLongText,
        Overlap,
        GapTooLarge,
        StartAfterEnd,
        OutOfBounds,
        Unsorted,
    }
}
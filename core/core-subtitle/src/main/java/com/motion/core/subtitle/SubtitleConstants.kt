package com.motion.core.subtitle

/**
 * Shared limits and labels for the subtitle subsystem.
 */
object SubtitleConstants {

    const val MAX_FILE_BYTES = 5 * 1024 * 1024L // 5 MB

    const val MIN_CUE_DURATION_MS = 500L
    const val MAX_CUE_DURATION_MS = 10_000L
    const val DEFAULT_MAX_LINE_LENGTH = 42
    const val NUDGE_SMALL_MS = 10L
    const val NUDGE_LARGE_MS = 100L

    const val MIME_SRT = "application/x-subrip"
    const val MIME_VTT = "text/vtt"
    const val MIME_ASS = "text/x-ssa"

    val MIME_TYPES: Map<String, String> = mapOf(
        "srt" to MIME_SRT,
        "vtt" to MIME_VTT,
        "ass" to MIME_ASS,
        "ssa" to MIME_ASS,
    )

    const val SAMPLE_SRT = """1
00:00:00,500 --> 00:00:03,000
Welcome to Zero Motion

2
00:00:03,500 --> 00:00:06,000
Subtitle editing has never been easier
"""
}
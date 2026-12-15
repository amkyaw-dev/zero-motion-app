package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * A single subtitle cue: text displayed between [startMs] and [endMs].
 *
 * Each [lines] entry corresponds to one visual line in the order they are
 * shown. [styleOverride] carries inline formatting parsed from the source
 * format.
 */
@Serializable
data class SubtitleCue(
    val id: String = "",
    val startMs: Long = 0,
    val endMs: Long = 0,
    val lines: List<String> = emptyList(),
    val styleOverride: CueStyleOverride = CueStyleOverride(),
    val tag: String? = null, // e.g. WebVTT voice "<v Narrator>" label
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0)

    init {
        require(startMs >= 0) { "Cue start must be >= 0" }
        require(endMs >= startMs) { "Cue end must be >= start" }
    }

    val plainText: String
        get() = lines.joinToString("\n") { line ->
            line.replace(Regex("<[^>]+>"), "").trim()
        }

    companion object {
        fun newId(): String = "cue-${java.util.UUID.randomUUID().toString().take(8)}"
    }
}
package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * A timeline of [SubtitleCue]s, ordered by start time.
 */
@Serializable
data class SubtitleTrack(
    val id: String = "",
    val name: String = "Subtitles",
    val enabled: Boolean = true,
    val style: SubtitleStyle = SubtitleStyle(),
    val format: SubtitleFormat = SubtitleFormat.SRT,
    val cues: List<SubtitleCue> = emptyList(),
) {
    val sortedCues: List<SubtitleCue> get() = cues.sortedWith(compareBy({ it.startMs }, { it.endMs }))

    fun cueAt(timeMs: Long): SubtitleCue? = sortedCues.firstOrNull { it.startMs <= timeMs && timeMs <= it.endMs }

    fun cuesInRange(fromMs: Long, toMs: Long): List<SubtitleCue> =
        sortedCues.filter { it.endMs >= fromMs && it.startMs <= toMs }

    val durationMs: Long get() = sortedCues.lastOrNull()?.endMs ?: 0L

    companion object {
        fun newId(): String = "sub-${java.util.UUID.randomUUID().toString().take(8)}"
    }
}
package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * A timeline containing ordered layers plus a subtitle track.
 */
@Serializable
data class Composition(
    val id: String = "",
    val name: String = "Composition",
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Float = 30f,
    val durationMs: Long = 10000,
    val backgroundColor: Long = 0xFF000000,
    val layers: List<Layer> = emptyList(),
    val subtitleTrack: SubtitleTrack = SubtitleTrack(),
) {
    val duration: Duration get() = Duration(durationMs)
}

/**
 * Millisecond duration with small friendly helpers.
 */
data class Duration(val ms: Long)

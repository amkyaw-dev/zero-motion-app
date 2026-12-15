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

@Serializable
data class Project(
    val id: String = "",
    val name: String = "Untitled",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val version: Int = 1,
    val activeCompositionId: String = "",
    val compositions: List<Composition> = emptyList(),
) {
    val activeComposition: Composition?
        get() = compositions.firstOrNull { it.id == activeCompositionId }
            ?: compositions.firstOrNull()

    fun withComposition(composition: Composition): Project {
        val updated = compositions.map { if (it.id == composition.id) composition else it }
        return copy(compositions = updated, updatedAt = System.currentTimeMillis())
    }
}
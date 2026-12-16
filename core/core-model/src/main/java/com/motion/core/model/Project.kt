package com.motion.core.model

import kotlinx.serialization.Serializable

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

package com.motion.core.model

import kotlinx.serialization.Serializable

enum class MaskMode {
    Add,
    Subtract,
    Intersect,
    Difference,
}

/**
 * A vector mask. Points are normalized to 0..1 of the layer bounds.
 */
@Serializable
data class Mask(
    val id: String = "",
    val name: String = "",
    val mode: MaskMode = MaskMode.Add,
    val points: List<MaskPoint> = emptyList(),
    val opacity: Property = Property(1f),
    val inverted: Boolean = false,
    val feather: Float = 0f,
)

@Serializable
data class MaskPoint(
    val x: Float,
    val y: Float,
    val inTangentX: Float = 0f,
    val inTangentY: Float = 0f,
    val outTangentX: Float = 0f,
    val outTangentY: Float = 0f,
)
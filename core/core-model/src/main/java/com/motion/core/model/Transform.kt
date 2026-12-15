package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * 2D transform of a layer. Translation is in pixels relative to the
 * composition, rotation in degrees clockwise.
 */
@Serializable
data class Transform(
    val anchorX: Property = Property(),
    val anchorY: Property = Property(),
    val positionX: Property = Property(),
    val positionY: Property = Property(),
    val scaleX: Property = Property(1f),
    val scaleY: Property = Property(1f),
    val rotation: Property = Property(),
    val opacity: Property = Property(1f),
) {
    val hasAnimation: Boolean
        get() = listOf(anchorX, anchorY, positionX, positionY, scaleX, scaleY, rotation, opacity)
            .any { it.isAnimated }
}
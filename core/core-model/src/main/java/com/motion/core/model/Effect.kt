package com.motion.core.model

import kotlinx.serialization.Serializable

enum class EffectType {
    DropShadow,
    Glow,
    Blur,
    ColorAdjust,
    ChromaticAberration,
    Vignette,
    Grain,
    Fill,
    SubtitleOutline,
}

/**
 * A visual effect attached to a layer. Parameter values are keyed by the
 * effect's own schema (see docs/project-format.md).
 */
@Serializable
data class Effect(
    val id: String = "",
    val name: String = "",
    val type: EffectType = EffectType.Blur,
    val enabled: Boolean = true,
    val parameters: Map<String, Float> = emptyMap(),
    val intensity: Float = 1f,
) {
    fun param(key: String, default: Float = 0f): Float = parameters[key] ?: default
}

@Serializable
data class DropShadowParams(
    val angleDegrees: Float = 120f,
    val distance: Float = 4f,
    val softness: Float = 8f,
    val color: Long = 0x000000FF,
    val opacity: Float = 0.75f,
)

@Serializable
data class ColorAdjustParams(
    val brightness: Float = 0f, // -1..1
    val contrast: Float = 0f,   // -1..1
    val saturation: Float = 0f, // -1..1
    val hue: Float = 0f,        // degrees
)
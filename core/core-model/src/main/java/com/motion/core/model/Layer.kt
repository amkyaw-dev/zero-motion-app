package com.motion.core.model

import kotlinx.serialization.Serializable

enum class LayerType {
    Image,
    Text,
    Shape,
    Video,
    Null,
}

/**
 * Base of every layer in a composition. Layers are drawn in [Composition.layers]
 * order; the last layer is the topmost.
 */
@Serializable
sealed class Layer {
    abstract val id: String
    abstract val name: String
    abstract val startTimeMs: Long
    abstract val durationMs: Long
    abstract val transform: Transform
    abstract val blendMode: BlendMode
    abstract val masks: List<Mask>
    abstract val effects: List<Effect>
    abstract val enabled: Boolean
    abstract val parentId: String
    open val locked: Boolean = false

    open val type: LayerType get() = LayerType.Null
    val endTimeMs: Long get() = startTimeMs + durationMs

    /** True when the layer has entered and not yet left the timeline. */
    fun isActiveAt(timeMs: Long): Boolean =
        enabled && timeMs >= startTimeMs && timeMs < endTimeMs

    /** Layer opacity at [timeMs] (keyframed via transform.opacity). */
    fun opacityAt(timeMs: Long): Float = transform.opacity.valueAt(timeMs)

    companion object {
        fun newId(prefix: String): String = "$prefix-${java.util.UUID.randomUUID().toString().take(8)}"
    }
}

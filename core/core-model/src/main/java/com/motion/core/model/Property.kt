package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * An animatable scalar property.
 *
 * When [keyframes] is empty the property is constant at [value];
 * otherwise [keyframes] fully drives the animation and [value] is the
 * baseline shown outside the keyframe span.
 */
@Serializable
data class Property(
    val value: Float = 0f,
    val keyframes: List<Keyframe> = emptyList(),
) {
    val isAnimated: Boolean get() = keyframes.isNotEmpty()

    /**
     * Evaluates the property at [timeMs]: keyframe interpolation when animated,
     * otherwise the constant [value].
     */
    fun valueAt(timeMs: Long): Float {
        if (keyframes.isEmpty()) return value
        val sorted = keyframes.sortedBy { it.timeMs }

        val first = sorted.first()
        if (timeMs <= first.timeMs) return first.value

        val last = sorted.last()
        if (timeMs >= last.timeMs) return last.value

        for (i in 0 until sorted.size - 1) {
            val from = sorted[i]
            val to = sorted[i + 1]
            if (timeMs in from.timeMs..to.timeMs) {
                if (from.hold) return from.value
                val span = (to.timeMs - from.timeMs).coerceAtLeast(1L)
                val t = (timeMs - from.timeMs).toFloat() / span.toFloat()
                return from.value + (to.value - from.value) * from.easing.value(t)
            }
        }
        return last.value
    }
}
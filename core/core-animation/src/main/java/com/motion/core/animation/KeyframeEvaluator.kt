package com.motion.core.animation

import com.motion.core.model.Keyframe
import com.motion.core.model.Property

/**
 * Evaluates keyframed [Property] values at a point in time. Mirrors
 * `Property.valueAt` but keeps the animation logic out of the model layer and
 * adds diagnostics for the editor.
 */
class KeyframeEvaluator {

    fun evaluate(property: Property, timeMs: Long): Float {
        if (property.keyframes.isEmpty()) return property.value
        return evaluate(property.keyframes, property.value, timeMs)
    }

    fun evaluate(keyframes: List<Keyframe>, baseline: Float, timeMs: Long): Float {
        if (keyframes.isEmpty()) return baseline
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
                val t = (timeMs - from.timeMs).toFloat() / span
                return Interpolator.ease(from.value, to.value, from.easing, t)
            }
        }
        return last.value
    }
}
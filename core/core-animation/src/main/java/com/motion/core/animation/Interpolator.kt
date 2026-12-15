package com.motion.core.animation

import com.motion.core.model.Easing

/**
 * Value interpolation helpers used by both [KeyframeEvaluator] and the editor's
 * preview scrubbing.
 */
object Interpolator {

    fun lerp(from: Float, to: Float, t: Float): Float = from + (to - from) * t.coerceIn(0f, 1f)

    fun ease(from: Float, to: Float, easing: Easing, t: Float): Float =
        lerp(from, to, easing.value(t.coerceIn(0f, 1f)))

    /** Round-trip a float through an easing for chained segments. */
    fun applyEasing(value: Float, easing: Easing): Float = easing.value(value.coerceIn(0f, 1f))
}
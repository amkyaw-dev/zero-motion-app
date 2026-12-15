package com.motion.core.animation.easing

import com.motion.core.model.Easing

/**
 * Cubic-bezier solver used by keyframe interpolation. `x` and `y` are both
 * functions of a hidden curve parameter `u`; given a linear `t` we find `u`
 * such that `x(u) == t` (bisection), then return `y(u)`.
 */
object BezierEasing {

    fun value(easing: Easing, t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)

        // Linear or symmetric beziers reduce to identity.
        if (easing.x1 == easing.y1 && easing.x2 == easing.y2) return clamped

        var low = 0f
        var high = 1f
        repeat(12) {
            val u = (low + high) / 2f
            val x = xOf(u, easing.x1, easing.x2)
            if (x < clamped) low = u else high = u
        }
        return yOf((low + high) / 2f, easing.y1, easing.y2)
    }

    /** x(u) for the given x control points. */
    fun xOf(u: Float, x1: Float, x2: Float): Float =
        3 * (1 - u) * (1 - u) * u * x1 + 3 * (1 - u) * u * u * x2 + u * u * u

    /** y(u) for the given y control points. */
    fun yOf(u: Float, y1: Float, y2: Float): Float =
        3 * (1 - u) * (1 - u) * u * y1 + 3 * (1 - u) * u * u * y2 + u * u * u
}
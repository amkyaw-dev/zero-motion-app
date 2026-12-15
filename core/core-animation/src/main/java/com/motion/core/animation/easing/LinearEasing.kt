package com.motion.core.animation.easing

/**
 * Straight-line interpolation.
 */
object LinearEasing {
    fun value(t: Float): Float = t.coerceIn(0f, 1f)
}
package com.motion.core.model

import kotlinx.serialization.Serializable
import kotlin.math.pow

/**
 * Cubic-bezier easing function, identified by its control points like CSS.
 */
@Serializable
data class Easing(
    val x1: Float = 0.25f,
    val y1: Float = 0.1f,
    val x2: Float = 0.25f,
    val y2: Float = 1.0f,
) {
    fun value(t: Float): Float = cubicBezier(t.coerceIn(0f, 1f))

    companion object {
        val Linear = Easing(0f, 0f, 1f, 1f)
        val EaseIn = Easing(0.42f, 0f, 1f, 1f)
        val EaseOut = Easing(0f, 0f, 0.58f, 1f)
        val EaseInOut = Easing(0.42f, 0f, 0.58f, 1f)

        private fun cubicBezier(t: Float, x1: Float = 0.25f, y1: Float = 0.1f, x2: Float = 0.25f, y2: Float = 1f): Float {
            if (x1 == y1 && x2 == y2) return t
            var a = 0f
            var b = 1f
            repeat(8) {
                val x = sampleX(a, x1, x2)
                if (kotlin.math.abs(x - t) < 1e-4f) return sampleY(a, y1, y2)
                if (x < t) a = (a + b) / 2f else b = (a + b) / 2f
            }
            val x = sampleX(a, x1, x2)
            if (kotlin.math.abs(x - t) < 1e-4f) return sampleY(a, y1, y2)
            return sampleY(a, y1, y2) + (t - x) * derivativeX(a, x1, x2)
        }

        private fun sampleX(t: Float, x1: Float, x2: Float): Float =
            3 * (1 - t).pow(2) * t * x1 + 3 * (1 - t) * t.pow(2) * x2 + t.pow(3)

        private fun sampleY(t: Float, y1: Float, y2: Float): Float =
            3 * (1 - t).pow(2) * t * y1 + 3 * (1 - t) * t.pow(2) * y2 + t.pow(3)

        private fun derivativeX(t: Float, x1: Float, x2: Float): Float =
            3 * (1 - t).pow(2) * x1 + 6 * (1 - t) * t * (x2 - x1) + 3 * t.pow(2) * (1 - x2)
    }
}

private fun Float.pow(exp: Int): Float {
    var result = 1f
    repeat(exp) { result *= this }
    return result
}
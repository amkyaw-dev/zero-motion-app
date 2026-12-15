package com.motion.core.common.extensions

/**
 * Clamps [this] into [min]..[max].
 */
fun Float.coerceIn(min: Float, max: Float): Float = when {
    this < min -> min
    this > max -> max
    else -> this
}

/**
 * Linearly interpolates between [a] and [b] by [amount] (0f..1f).
 */
fun Float.lerp(a: Float, b: Float, amount: Float): Float = a + (b - a) * amount.coerceIn(0f, 1f)

/**
 * Maps [this] from the source range [fromMin]..[fromMax] into [toMin]..[toMax].
 */
fun Float.remap(fromMin: Float, fromMax: Float, toMin: Float, toMax: Float): Float {
    if (fromMax == fromMin) return toMin
    val t = (this - fromMin) / (fromMax - fromMin)
    return toMin + (toMax - toMin) * t
}

/**
 * Rounds to [places] decimal places.
 */
fun Float.roundTo(places: Int): Float {
    val factor = 10f.pow(places)
    return kotlin.math.round(this * factor) / factor
}

private fun Float.pow(exp: Int): Float {
    var result = 1f
    repeat(exp) { result *= this }
    return result
}
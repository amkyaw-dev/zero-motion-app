package com.motion.core.engine.compositor

import com.motion.core.model.Transform
import kotlin.math.cos
import kotlin.math.sin

/**
 * 2D transform helpers producing column-major 4x4 matrices for GLSL.
 */
object MatrixUtil {

    fun identity(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f,
        0f, 0f, 1f, 0f,
        0f, 0f, 0f, 1f,
    )

    /** Translation, scale and rotation about [anchor]. */
    fun modelMatrix(
        translateX: Float,
        translateY: Float,
        scaleX: Float,
        scaleY: Float,
        rotationDegrees: Float,
        anchorX: Float,
        anchorY: Float,
    ): FloatArray {
        val r = Math.toRadians(rotationDegrees.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()

        val tx = translateX - anchorX * c * scaleX + anchorY * s * scaleY
        val ty = translateY - anchorX * s * scaleX - anchorY * c * scaleY

        return floatArrayOf(
            c * scaleX, s * scaleX, 0f, 0f,
            -s * scaleY, c * scaleY, 0f, 0f,
            0f, 0f, 1f, 0f,
            tx, ty, 0f, 1f,
        )
    }

    /** Same but directly from a [Transform] with constant values. */
    fun fromTransform(transform: Transform, anchorX: Float, anchorY: Float): FloatArray =
        fromTransform(transform, -1L, anchorX, anchorY)

    /**
     * From a [Transform] evaluated at [timeMs] (pass -1L to skip keyframe
     * evaluation and use constant values).
     */
    fun fromTransform(transform: Transform, timeMs: Long, anchorX: Float, anchorY: Float): FloatArray {
        val tx = if (timeMs >= 0) transform.positionX.valueAt(timeMs) else transform.positionX.value
        val ty = if (timeMs >= 0) transform.positionY.valueAt(timeMs) else transform.positionY.value
        val sx = if (timeMs >= 0) transform.scaleX.valueAt(timeMs) else transform.scaleX.value
        val sy = if (timeMs >= 0) transform.scaleY.valueAt(timeMs) else transform.scaleY.value
        val rot = if (timeMs >= 0) transform.rotation.valueAt(timeMs) else transform.rotation.value
        return modelMatrix(tx, ty, sx, sy, rot, anchorX, anchorY)
    }

    fun multiply(a: FloatArray, b: FloatArray): FloatArray {
        val out = FloatArray(16)
        for (col in 0 until 4) {
            for (row in 0 until 4) {
                var sum = 0f
                for (k in 0 until 4) sum += a[k * 4 + row] * b[col * 4 + k]
                out[col * 4 + row] = sum
            }
        }
        return out
    }
}

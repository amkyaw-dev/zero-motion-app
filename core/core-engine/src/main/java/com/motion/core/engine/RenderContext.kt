package com.motion.core.engine

import android.opengl.GLES30

/**
 * Holds the OpenGL state the renderer needs for one frame: the target and the
 * projection matrix used by every shader.
 */
class RenderContext(
    val target: RenderTarget,
    val projection: FloatArray,
) {
    val viewportWidth: Int get() = target.width
    val viewportHeight: Int get() = target.height

    fun beginFrame() {
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glClearColor(0f, 0f, 0f, 1f)
        target.bind()
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
    }

    companion object {
        fun ortho(width: Int, height: Int): FloatArray {
            val m = FloatArray(16)
            val left = 0f
            val right = width.toFloat()
            val bottom = height.toFloat()
            val top = 0f
            val near = -1f
            val far = 1f
            m[0] = 2f / (right - left)
            m[5] = 2f / (top - bottom)
            m[10] = -2f / (far - near)
            m[12] = -(right + left) / (right - left)
            m[13] = -(top + bottom) / (top - bottom)
            m[14] = -(far + near) / (far - near)
            m[15] = 1f
            return m
        }
    }
}

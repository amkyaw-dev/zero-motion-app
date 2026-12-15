package com.motion.core.engine

import android.opengl.GLES30
import com.motion.core.engine.gl.GLFramebuffer
import com.motion.core.engine.gl.GLTexture

/**
 * Where the renderer draws: either the default framebuffer or an FBO [texture].
 */
sealed interface RenderTarget {
    val width: Int
    val height: Int

    fun bind() {
        when (this) {
            is Screen -> {
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
                GLES30.glViewport(0, 0, width, height)
            }
            is Offscreen -> framebuffer.bind()
        }
    }

    data class Screen(override val width: Int, override val height: Int) : RenderTarget

    data class Offscreen(val framebuffer: GLFramebuffer) : RenderTarget {
        override val width: Int get() = framebuffer.width
        override val height: Int get() = framebuffer.height
        val texture: GLTexture get() = framebuffer.colorTexture
    }
}

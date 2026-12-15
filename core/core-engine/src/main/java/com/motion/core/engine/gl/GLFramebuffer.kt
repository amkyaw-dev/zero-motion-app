package com.motion.core.engine.gl

import android.opengl.GLES30

/**
 * An offscreen render target backed by a color texture and, optionally, a
 * depth renderbuffer.
 */
class GLFramebuffer private constructor(
    val id: Int,
    val colorTexture: GLTexture,
    val width: Int,
    val height: Int,
) {
    fun bind() {
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, id)
        GLES30.glViewport(0, 0, width, height)
    }

    fun unbind() {
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
    }

    fun delete() {
        GLES30.glDeleteFramebuffers(1, intArrayOf(id), 0)
        colorTexture.delete()
    }

    companion object {
        fun create(width: Int, height: Int, withDepth: Boolean = false): GLFramebuffer {
            val color = GLTexture.create(width, height)
            val ids = IntArray(1)
            GLES30.glGenFramebuffers(1, ids, 0)
            val id = ids[0]
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, id)

            val depthBuffer = IntArray(1)
            if (withDepth) {
                GLES30.glGenRenderbuffers(1, depthBuffer, 0)
                GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, depthBuffer[0])
                GLES30.glRenderbufferStorage(
                    GLES30.GL_RENDERBUFFER,
                    GLES30.GL_DEPTH_COMPONENT16,
                    width,
                    height,
                )
                GLES30.glFramebufferRenderbuffer(
                    GLES30.GL_FRAMEBUFFER,
                    GLES30.GL_DEPTH_ATTACHMENT,
                    GLES30.GL_RENDERBUFFER,
                    depthBuffer[0],
                )
            }

            GLES30.glFramebufferTexture2D(
                GLES30.GL_FRAMEBUFFER,
                GLES30.GL_COLOR_ATTACHMENT0,
                GLES30.GL_TEXTURE_2D,
                color.id,
                0,
            )
            val status = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER)
            if (status != GLES30.GL_FRAMEBUFFER_COMPLETE) {
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
                throw IllegalStateException("Framebuffer incomplete: $status")
            }
            return GLFramebuffer(id, color, width, height)
        }
    }
}

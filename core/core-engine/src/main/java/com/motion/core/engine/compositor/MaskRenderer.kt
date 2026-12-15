package com.motion.core.engine.compositor

import android.opengl.GLES30
import com.motion.core.engine.gl.GLFramebuffer
import com.motion.core.engine.gl.GLProgram
import com.motion.core.engine.gl.GLTexture
import com.motion.core.engine.gl.shaders.Shaders
import com.motion.core.model.Mask
import com.motion.core.model.MaskPoint
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/**
 * Renders vector masks (normalized polygons) into an alpha-only texture that
 * the compositor multiplies onto a layer.
 */
class MaskRenderer {

    private val program = GLProgram.link(Shaders.FULLSCREEN_VERTEX, MASK_FRAGMENT)

    /**
     * Produces an RGBA texture (size = layer [width]x[height]) whose alpha
     * channel is the mask coverage for [masks].
     */
    fun render(masks: List<Mask>, width: Int, height: Int): GLTexture {
        val target = GLFramebuffer.create(width, height)
        target.bind()
        GLES30.glClearColor(0f, 0f, 0f, 0f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE)

        program.use()
        program.setUniform("u_maskColor", 1f, 1f, 1f, 1f)

        masks.forEach { mask ->
            if (mask.points.size < 3) return@forEach
            if (mask.mode == com.motion.core.model.MaskMode.Subtract) {
                GLES30.glBlendFunc(GLES30.GL_ZERO, GLES30.GL_ONE_MINUS_SRC_ALPHA)
            }
            val triangles = triangulateFan(mask.points, width, height)
            triangles.position(0)
            GLES30.glEnableVertexAttribArray(0)
            GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 8, triangles)
            GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, triangles.remaining() / 2)
            GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE)
        }

        return target.colorTexture
    }

    /**
     * Simple ear-clipping-free fan triangulation is enough for convex-ish mask
     * shapes; indices into the normalized polygon → device coordinates.
     */
    private fun triangulateFan(points: List<MaskPoint>, width: Int, height: Int): FloatBuffer {
        val coords = java.util.ArrayList<Float>(points.size * 6)
        val origin = points.first()
        for (i in 1 until points.size - 1) {
            coords.add(origin.x * width); coords.add(origin.y * height)
            coords.add(points[i].x * width); coords.add(points[i].y * height)
            coords.add(points[i + 1].x * width); coords.add(points[i + 1].y * height)
        }
        return ByteBuffer.allocateDirect(coords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(coords.toFloatArray()); position(0) }
    }

    fun release() = program.delete()

    private companion object {
        val MASK_FRAGMENT = """#version 300 es
precision mediump float;
uniform vec4 u_maskColor;
out vec4 fragColor;
void main() {
    fragColor = u_maskColor;
}
"""
    }
}
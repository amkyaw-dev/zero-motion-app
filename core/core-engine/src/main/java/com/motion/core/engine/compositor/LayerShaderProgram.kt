package com.motion.core.engine.compositor

import android.opengl.GLES30
import com.motion.core.engine.gl.GLProgram
import com.motion.core.engine.gl.GLTexture
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/**
 * Ready-to-use textured-quad program with a shared unit quad that every layer
 * and the subtitle renderer reuse. Vertices are in *screen pixel* space via an
 * orthographic projection supplied per draw.
 *
 * Quad layout: position (x,y) + uv (u,v), interleaved, 4 vertices.
 */
class LayerShaderProgram(
    vertexSource: String = DEFAULT_VERTEX,
    fragmentSource: String = DEFAULT_FRAGMENT,
) {
    private val program = GLProgram.link(vertexSource, fragmentSource)
    private val aPosition: Int
    private val aTexCoord: Int
    private val quad: FloatBuffer

    init {
        program.use()
        aPosition = GLES30.glGetAttribLocation(program.id, "aPosition")
        aTexCoord = GLES30.glGetAttribLocation(program.id, "aTexCoord")

        quad = ByteBuffer.allocateDirect(QUAD_VERTICES.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(QUAD_VERTICES)
                position(0)
            }
    }

    /**
     * Draws [texture] as a quad within [bounds] (pixel RectF-ish array:
     * left, top, right, bottom) combined with [transformMatrix] (layer space)
     * and [projection].
     */
    fun draw(
        texture: GLTexture,
        projection: FloatArray,
        transformMatrix: FloatArray,
        bounds: FloatArray, // [left, top, right, bottom]
        opacity: Float,
        blendMode: Int = GLES30.GL_SRC_ALPHA,
    ) {
        program.use()
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendEquation(GLES30.GL_FUNC_ADD)
        if (blendMode == GLES30.GL_SRC_ALPHA) {
            GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        } else {
            GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE)
        }

        val model = MatrixUtil.multiply(projection, transformMatrix)
        program.setMatrix("uProjection", model)
        program.setUniform("u_texture", 0)
        program.setUniform("u_opacity", opacity)

        texture.bind(0)
        bindQuad(bounds)

        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
    }

    fun release() = program.delete()

    private fun bindQuad(bounds: FloatArray) {
        GLES30.glEnableVertexAttribArray(aPosition)
        GLES30.glEnableVertexAttribArray(aTexCoord)
        GLES30.glVertexAttribPointer(aPosition, 2, GLES30.GL_FLOAT, false, 16, quad)
        GLES30.glVertexAttribPointer(aTexCoord, 2, GLES30.GL_FLOAT, false, 16, quad.position(4))
        quad.position(0)
    }

    private companion object {
        val DEFAULT_VERTEX = """
            #version 300 es
            layout(location = 0) in vec2 aPosition;
            layout(location = 1) in vec2 aTexCoord;
            uniform mat4 uProjection;
            out vec2 v_texCoord;
            void main() {
                v_texCoord = aTexCoord;
                gl_Position = uProjection * vec4(aPosition, 0.0, 1.0);
            }
        """.trimIndent()

        val DEFAULT_FRAGMENT = """
            #version 300 es
            precision mediump float;
            in vec2 v_texCoord;
            uniform sampler2D u_texture;
            uniform float u_opacity;
            out vec4 fragColor;
            void main() {
                vec4 color = texture(u_texture, v_texCoord);
                fragColor = vec4(color.rgb, color.a * u_opacity);
            }
        """.trimIndent()

        val QUAD_VERTICES = floatArrayOf(
            // x, y, u, v
            0f, 0f, 0f, 0f,
            1f, 0f, 1f, 0f,
            0f, 1f, 0f, 1f,
            1f, 1f, 1f, 1f,
        )
    }
}
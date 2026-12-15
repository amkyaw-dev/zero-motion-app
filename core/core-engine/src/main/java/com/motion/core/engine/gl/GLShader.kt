package com.motion.core.engine.gl

import android.opengl.GLES30

/**
 * A single compiled OpenGL shader stage.
 */
class GLShader private constructor(val id: Int, val type: Int) {

    fun delete() {
        if (id != 0) GLES30.glDeleteShader(id)
    }

    companion object {
        fun compile(source: String, type: Int): GLShader {
            val id = GLES30.glCreateShader(type)
            if (id == 0) throw IllegalStateException("Could not create shader (type=$type)")
            GLES30.glShaderSource(id, source)
            GLES30.glCompileShader(id)

            val status = IntArray(1)
            GLES30.glGetShaderiv(id, GLES30.GL_COMPILE_STATUS, status, 0)
            if (status[0] == 0) {
                val log = GLES30.glGetShaderInfoLog(id)
                GLES30.glDeleteShader(id)
                throw IllegalStateException("Shader compile failed: $log")
            }
            return GLShader(id, type)
        }

        fun vertex(source: String): GLShader = compile(source, GLES30.GL_VERTEX_SHADER)
        fun fragment(source: String): GLShader = compile(source, GLES30.GL_FRAGMENT_SHADER)
    }
}

package com.motion.core.engine.gl

import android.opengl.GLES30

/**
 * A linked shader program with typed uniform access.
 */
class GLProgram private constructor(val id: Int) {

    fun use() = GLES30.glUseProgram(id)

    fun uniformLocation(name: String): Int =
        GLES30.glGetUniformLocation(id, name)

    fun setUniform(name: String, value: Float) {
        val loc = uniformLocation(name)
        if (loc >= 0) GLES30.glUniform1f(loc, value)
    }

    fun setUniform(name: String, v0: Float, v1: Float) {
        val loc = uniformLocation(name)
        if (loc >= 0) GLES30.glUniform2f(loc, v0, v1)
    }

    fun setUniform(name: String, v0: Float, v1: Float, v2: Float, v3: Float) {
        val loc = uniformLocation(name)
        if (loc >= 0) GLES30.glUniform4f(loc, v0, v1, v2, v3)
    }

    fun setUniform(name: String, value: Int) {
        val loc = uniformLocation(name)
        if (loc >= 0) GLES30.glUniform1i(loc, value)
    }

    fun setMatrix(name: String, matrix: FloatArray) {
        val loc = uniformLocation(name)
        if (loc >= 0) GLES30.glUniformMatrix4fv(loc, 1, false, matrix, 0)
    }

    fun delete() {
        if (id != 0) GLES30.glDeleteProgram(id)
    }

    companion object {
        fun link(vertexSource: String, fragmentSource: String): GLProgram {
            val vertex = GLShader.vertex(vertexSource)
            val fragment = GLShader.fragment(fragmentSource)
            try {
                val id = GLES30.glCreateProgram()
                if (id == 0) throw IllegalStateException("Could not create program")
                GLES30.glAttachShader(id, vertex.id)
                GLES30.glAttachShader(id, fragment.id)
                GLES30.glLinkProgram(id)

                val status = IntArray(1)
                GLES30.glGetProgramiv(id, GLES30.GL_LINK_STATUS, status, 0)
                if (status[0] == 0) {
                    val log = GLES30.glGetProgramInfoLog(id)
                    GLES30.glDeleteProgram(id)
                    throw IllegalStateException("Program link failed: $log")
                }
                return GLProgram(id)
            } finally {
                vertex.delete()
                fragment.delete()
            }
        }
    }
}

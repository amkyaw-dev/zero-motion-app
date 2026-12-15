package com.motion.core.engine.gl

import android.graphics.Bitmap
import android.opengl.GLES30

/**
 * Wraps a GL texture id and uploads bitmaps to it.
 */
class GLTexture(val id: Int, val width: Int, val height: Int) {

    fun bind(slot: Int = 0) {
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0 + slot)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, id)
    }

    fun delete() {
        GLES30.glDeleteTextures(1, intArrayOf(id), 0)
    }

    companion object {
        fun create(width: Int, height: Int, internalFormat: Int = GLES30.GL_RGBA8): GLTexture {
            val ids = IntArray(1)
            GLES30.glGenTextures(1, ids, 0)
            val id = ids[0]
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, id)
            GLES30.glTexImage2D(
                GLES30.GL_TEXTURE_2D, 0, internalFormat,
                width, height, 0,
                GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, null,
            )
            configureSampling()
            return GLTexture(id, width, height)
        }

        fun fromBitmap(bitmap: Bitmap): GLTexture {
            val ids = IntArray(1)
            GLES30.glGenTextures(1, ids, 0)
            val id = ids[0]
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, id)
            GLES30.glTexImage2D(
                GLES30.GL_TEXTURE_2D, 0, GLES30.GL_RGBA,
                bitmap.width, bitmap.height, 0,
                GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE,
                java.nio.ByteBuffer.wrap(toRgbaPixels(bitmap)),
            )
            configureSampling()
            return GLTexture(id, bitmap.width, bitmap.height)
        }

        private fun configureSampling() {
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        }

        private fun toRgbaPixels(bitmap: Bitmap): ByteArray {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            val out = ByteArray(pixels.size * 4)
            var i = 0
            for (pixel in pixels) {
                out[i++] = ((pixel shr 16) and 0xFF).toByte()
                out[i++] = ((pixel shr 8) and 0xFF).toByte()
                out[i++] = (pixel and 0xFF).toByte()
                out[i++] = ((pixel shr 24) and 0xFF).toByte()
            }
            return out
        }
    }
}

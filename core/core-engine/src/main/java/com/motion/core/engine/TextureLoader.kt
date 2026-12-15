package com.motion.core.engine

import android.graphics.Bitmap
import com.motion.core.engine.gl.GLTexture

/**
 * Bitmap → GL texture with an LRU of recently used bitmaps to avoid
 * re-uploading the same asset every frame.
 */
class TextureLoader(private val maxCache: Int = 32) {

    private val textureIds = object : LinkedHashMap<String, GLTexture>(maxCache, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<String, GLTexture>?,
        ): Boolean {
            if (size > maxCache) {
                eldest?.value?.delete()
                return true
            }
            return false
        }
    }

    fun load(key: String, bitmap: Bitmap): GLTexture {
        textureIds[key]?.let { return it }
        val texture = GLTexture.fromBitmap(bitmap)
        textureIds[key] = texture
        return texture
    }

    fun evict(key: String) {
        textureIds.remove(key)?.delete()
    }

    fun clear() {
        textureIds.values.forEach { it.delete() }
        textureIds.clear()
    }
}

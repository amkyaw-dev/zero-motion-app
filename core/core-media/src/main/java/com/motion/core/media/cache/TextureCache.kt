package com.motion.core.media.cache

import android.graphics.Bitmap
import java.util.LinkedHashMap

/**
 * LRU cache of decoded bitmaps keyed by asset id. Both the editor thumbnail
 * lists and the overlay renderer share this to avoid re-decoding.
 */
class TextureCache(private val maxEntries: Int = 24) {

    private val cache = object : LinkedHashMap<String, Bitmap>(maxEntries, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean {
            if (size > maxEntries) {
                eldest?.value?.recycle()
                return true
            }
            return false
        }
    }

    fun get(key: String): Bitmap? = cache[key]

    fun put(key: String, bitmap: Bitmap) {
        cache[key] = bitmap
    }

    fun getOrPut(key: String, loader: () -> Bitmap?): Bitmap? {
        cache[key]?.let { return it }
        val loaded = loader() ?: return null
        cache[key] = loaded
        return loaded
    }

    fun evict(key: String) {
        cache.remove(key)?.recycle()
    }

    fun clear() {
        cache.values.forEach { it.recycle() }
        cache.clear()
    }

    fun size(): Int = cache.size
}
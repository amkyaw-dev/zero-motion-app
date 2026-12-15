package com.motion.core.media.cache

import android.graphics.Bitmap
import java.util.LinkedHashMap

/**
 * Caches decoded video frames keyed by (assetId, frameIndex). Scrubbing the
 * timeline seeks by milliseconds; caching a small window of already-decoded
 * frames keeps scrubbing responsive.
 */
class FrameCache(private val maxFrames: Int = 12) {

    data class Key(val assetId: String, val frameIndex: Long)

    private val cache = object : LinkedHashMap<Key, Bitmap>(maxFrames, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, Bitmap>?): Boolean {
            if (size > maxFrames) {
                eldest?.value?.recycle()
                return true
            }
            return false
        }
    }

    fun get(assetId: String, frameIndex: Long): Bitmap? = cache[Key(assetId, frameIndex)]

    fun put(assetId: String, frameIndex: Long, bitmap: Bitmap) {
        cache[Key(assetId, frameIndex)] = bitmap
    }

    fun invalidate(assetId: String) {
        val keys = cache.keys.filter { it.assetId == assetId }
        keys.forEach { key ->
            cache.remove(key)?.recycle()
        }
    }

    fun clear() {
        cache.values.forEach { it.recycle() }
        cache.clear()
    }
}
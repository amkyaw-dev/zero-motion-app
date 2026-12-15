package com.motion.core.engine.subtitle

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleStyle
import java.util.LinkedHashMap

/**
 * LRU cache of rendered cue bitmaps keyed by (cue text, style fingerprint,
 * render size). Rendering text every frame is expensive; cue content changes
 * rarely, so caching is a big win while scrubbing the timeline.
 */
class SubtitleTextureCache(
    private val factory: SubtitleBitmapFactory = SubtitleBitmapFactory(),
    maxEntries: Int = 48,
) {
    private val cache = object : LinkedHashMap<String, SubtitleBitmapFactory.Result>(maxEntries, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SubtitleBitmapFactory.Result>?): Boolean =
            size > maxEntries
    }

    fun get(
        cue: SubtitleCue,
        style: SubtitleStyle,
        maxWidthPx: Float,
        scaleFactor: Float = 1f,
    ): SubtitleBitmapFactory.Result {
        val key = keyOf(cue, style, maxWidthPx, scaleFactor)
        val cached = cache[key]
        if (cached != null) return cached
        val created = factory.create(cue, style, maxWidthPx, scaleFactor)
        cache[key] = created
        return created
    }

    fun invalidateAll() = cache.clear()

    fun size(): Int = cache.size

    private fun keyOf(cue: SubtitleCue, style: SubtitleStyle, maxWidthPx: Float, scaleFactor: Float): String =
        buildString {
            append(cue.lines.joinToString("|"))
            append('@').append(cue.styleOverride.fontSize ?: style.fontSize)
            append('@').append(style.outlineWidth).append(style.outlineColor)
            append('@').append(style.fillColor).append('@').append(maxWidthPx.toInt())
            append('@').append(scaleFactor)
        }
}
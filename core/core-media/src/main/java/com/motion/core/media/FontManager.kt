package com.motion.core.media

import android.graphics.Typeface
import java.util.concurrent.ConcurrentHashMap

/**
 * Resolves a font family name (from a subtitle style or text layer) to a
 * [Typeface] with a small cache. Defaults to the system sans-serif when the
 * requested family is unavailable.
 */
class FontManager {

    private val cache = ConcurrentHashMap<String, Typeface>()

    fun typeface(family: String?, weight: Int = 400, italic: Boolean = false): Typeface {
        val key = "$family|$weight|$italic"
        cache[key]?.let { return it }

        val resolved = resolve(family, weight, italic)
        cache[key] = resolved
        return resolved
    }

    private fun resolve(family: String?, weight: Int, italic: Boolean): Typeface {
        val style = when {
            italic && weight >= 600 -> Typeface.BOLD_ITALIC
            italic -> Typeface.ITALIC
            weight >= 600 -> Typeface.BOLD
            else -> Typeface.NORMAL
        }
        if (family.isNullOrBlank() || family == "sans-serif") {
            return Typeface.create(Typeface.DEFAULT, style)
        }
        val fromName = runCatching { Typeface.create(family, style) }.getOrNull()
        if (fromName != null && fromName != Typeface.DEFAULT) return fromName
        if (weight >= 600) {
            return Typeface.create(Typeface.create("sans-serif", style), weight)
        }
        return Typeface.create(family, style)
    }

    fun clear() = cache.clear()
}
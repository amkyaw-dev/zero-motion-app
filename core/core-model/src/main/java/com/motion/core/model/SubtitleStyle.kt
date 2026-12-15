package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * Anchor positions on the preview area, arranged like a 3x3 grid.
 */
enum class SubtitleAnchor(val column: Int, val row: Int) {
    TopLeft(0, 0),
    TopCenter(1, 0),
    TopRight(2, 0),
    MiddleLeft(0, 1),
    MiddleCenter(1, 1),
    MiddleRight(2, 1),
    BottomLeft(0, 2),
    BottomCenter(1, 2),
    BottomRight(2, 2),
}

/**
 * Visual style shared by every cue on a [SubtitleTrack] unless a cue overrides
 * it. Colors are ARGB int values stored as [Long] for easy hex handling.
 */
@Serializable
data class SubtitleStyle(
    val fontFamily: String = "sans-serif",
    val fontSize: Float = 48f,
    val fontWeight: Int = 400,          // 100..900
    val fillColor: Long = 0xFFFFFFFF,
    val outlineColor: Long = 0xFF000000,
    val outlineWidth: Float = 2f,
    val shadowColor: Long = 0xFF000000,
    val shadowBlur: Float = 4f,
    val shadowOffsetX: Float = 0f,
    val shadowOffsetY: Float = 2f,
    val backgroundEnabled: Boolean = false,
    val backgroundColor: Long = 0x80000000,
    val anchor: SubtitleAnchor = SubtitleAnchor.BottomCenter,
    val marginBottomPx: Float = 48f,
    val lineSpacing: Float = 1.25f,
    val letterSpacing: Float = 0f,
    val uppercase: Boolean = false,
    val italic: Boolean = false,
    val bold: Boolean = false,
) {
    val effectiveWeight: Int
        get() = if (bold) 700 else fontWeight
}

/**
 * Per-cue visual overrides parsed from inline tags (e.g. `<i>`, `<b>` and
 * WebVTT voice labels). Null values fall back to the track [SubtitleStyle].
 */
@Serializable
data class CueStyleOverride(
    val fontFamily: String? = null,
    val fontSize: Float? = null,
    val fillColor: Long? = null,
    val outlineColor: Long? = null,
    val outlineWidth: Float? = null,
    val bold: Boolean? = null,
    val italic: Boolean? = null,
)
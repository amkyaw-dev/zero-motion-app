package com.motion.core.export.subtitle

import android.graphics.Bitmap
import com.motion.core.engine.subtitle.SubtitleBitmapFactory
import com.motion.core.engine.subtitle.SubtitleTextureCache
import com.motion.core.export.VideoEncoder
import com.motion.core.model.SubtitleTrack

/**
 * Produces the per-frame overlay bitmaps that bake subtitles into the exported
 * video. Each frame asks for the active cue at its timestamp; the cue bitmap is
 * rasterised once and reused through the texture cache.
 */
class SubtitleBurnInExporter(
    private val track: SubtitleTrack,
    private val textureCache: SubtitleTextureCache = SubtitleTextureCache(SubtitleBitmapFactory()),
) : VideoEncoder.FrameOverlay {

    /** Horizontal width (px) used when rasterising cue text for crisp output. */
    private val overlayWidth = 1728

    override fun overlayForTimestampUs(timestampUs: Long): Bitmap? {
        if (!track.enabled) return null
        val timeMs = timestampUs / 1000
        val cue = track.cueAt(timeMs) ?: return null
        return textureCache.get(cue, track.style, overlayWidth.toFloat(), 2f).bitmap
    }

    fun release() = textureCache.invalidateAll()
}
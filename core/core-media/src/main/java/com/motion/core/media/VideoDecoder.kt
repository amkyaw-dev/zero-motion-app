package com.motion.core.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.motion.core.media.cache.FrameCache
import com.motion.core.model.VideoLayer

/**
 * Grabs video frames at a requested time for the preview and burn-in paths.
 *
 * Uses [MediaMetadataRetriever] for simple deterministic frame extraction in
 * the editor preview; for full playback the app uses Media3 ExoPlayer on the
 * playback surface instead.
 */
class VideoDecoder(private val context: Context) {

    fun interface UriResolver {
        /** Resolves a [VideoLayer]'s asset to a playable [Uri]. */
        fun resolve(layer: VideoLayer): Uri?
    }

    private val retrieverCache = object : android.util.LruCache<String, MediaMetadataRetriever>(4) {
        override fun entryRemoved(
            evicted: Boolean,
            key: String?,
            oldValue: MediaMetadataRetriever?,
            newValue: MediaMetadataRetriever?,
        ) {
            oldValue?.release()
        }
    }

    private val frameCache = FrameCache()

    /**
     * Extracts a bitmap at [timeMs]. Returns null when the position is out of
     * range or the asset cannot be resolved.
     */
    fun decodeFrame(frame: VideoLayer, timeMs: Long, resolver: UriResolver): Bitmap? {
        val assetId = frame.assetId
        if (assetId.isEmpty()) return null

        val frameIndex = timeMs / 100
        frameCache.get(assetId, frameIndex)?.let { return it }

        val uri = resolver.resolve(frame) ?: return null
        val retriever = retrieverFor(assetId)
        runCatching {
            retriever.setDataSource(context, uri)
            retriever.getFrameAtTime(timeMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        }.getOrNull()?.let { bitmap ->
            frameCache.put(assetId, frameIndex, bitmap)
            return bitmap
        }
        return null
    }

    private fun retrieverFor(assetId: String): MediaMetadataRetriever =
        retrieverCache.get(assetId) ?: MediaMetadataRetriever().also { retrieverCache.put(assetId, it) }

    fun invalidate(assetId: String) {
        retrieverCache.remove(assetId)
        frameCache.invalidate(assetId)
    }
}
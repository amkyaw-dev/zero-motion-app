package com.motion.core.subtitle.serializer

import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack

/**
 * Serializes a [SubtitleTrack] back into subtitle file text.
 */
interface SubtitleSerializer {
    val format: SubtitleFormat
    fun serialize(track: SubtitleTrack): String

    companion object {
        val SRT: SubtitleSerializer = SrtSerializer()
        val VTT: SubtitleSerializer = VttSerializer()
    }
}
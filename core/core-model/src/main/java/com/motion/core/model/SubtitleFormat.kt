package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * Supported subtitle formats. [SubtitleFormat] is used both as a parse target
 * and an export target.
 */
@Serializable
enum class SubtitleFormat(val extension: String, val displayName: String) {
    SRT("srt", "SubRip (.srt)"),
    VTT("vtt", "WebVTT (.vtt)"),
    ASS("ass", "Advanced SubStation (.ass)"),
    ;

    companion object {
        fun fromExtension(ext: String): SubtitleFormat? = entries.firstOrNull {
            it.extension.equals(ext, ignoreCase = true)
        }
    }
}
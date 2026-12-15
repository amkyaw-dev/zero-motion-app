package com.motion.core.export

/**
 * Description of the file that [ExportEngine] will produce.
 */
data class ExportConfig(
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Float = 30f,
    val videoBitrate: Int = 8_000_000,
    val audioBitrate: Int = 192_000,
    val frameRateMs: Long = 0, // 0 = infer from fps
    val burnInSubtitles: Boolean = false,
    val exportAudio: Boolean = true,
    val outputMimeType: String = "video/mp4",
    val subtitleFormat: com.motion.core.model.SubtitleFormat = com.motion.core.model.SubtitleFormat.SRT,
) {
    val frameIntervalMs: Long
        get() = if (frameRateMs > 0) frameRateMs else (1000f / fps).toLong()
}
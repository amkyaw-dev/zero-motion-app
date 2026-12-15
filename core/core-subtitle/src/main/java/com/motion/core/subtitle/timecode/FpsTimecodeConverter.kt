package com.motion.core.subtitle.timecode

import kotlin.math.roundToLong

/**
 * Converts between frame numbers and milliseconds for a given fps.
 *
 * Useful for ASS `.ass` files (which carry `[Events]` in frame-aware
 * `H:MM:SS.cc` centisecond timecodes) and for nudging cues by whole frames.
 */
class FpsTimecodeConverter(private val fps: Float) {

    init {
        require(fps > 0f) { "fps must be positive" }
    }

    fun framesToMs(frame: Long): Long = (frame * 1000.0 / fps).roundToLong()

    fun msToFrames(timeMs: Long): Long = (timeMs * fps / 1000.0).roundToLong()

    fun frameDurationMs(): Long = (1000.0 / fps).roundToLong()

    /**
     * Format [timeMs] as ASS centisecond time `H:MM:SS.cc`.
     */
    fun toAssTimecode(timeMs: Long): String {
        val centis = (timeMs / 10.0).roundToLong()
        val totalSeconds = centis / 100L
        val centiRemainder = (centis % 100L).toString().padStart(2, '0')
        val seconds = totalSeconds % 60L
        val minutes = (totalSeconds / 60L) % 60L
        val hours = totalSeconds / 3600L
        return "$hours:${
            minutes.toString().padStart(2, '0')
        }:${seconds.toString().padStart(2, '0')}.$centiRemainder"
    }

    /**
     * Parses an ASS centisecond timestamp (e.g. `0:00:01.50`) to ms.
     */
    fun fromAssTimecode(timecode: String): Long {
        val parts = Regex("""(\d+):(\d{1,2}):(\d{1,2})(?:\.(\d{1,2}))?""").matchEntire(timecode.trim())
            ?: throw IllegalArgumentException("Invalid ASS timecode: $timecode")
        val hours = parts.groupValues[1].toLong()
        val minutes = parts.groupValues[2].toLong()
        val seconds = parts.groupValues[3].toLong()
        val centis = parts.groupValues[4].ifEmpty { "0" }.padEnd(2, '0').toLong()
        return hours * 3_600_000L + minutes * 60_000L + seconds * 1000L + centis * 10L
    }
}
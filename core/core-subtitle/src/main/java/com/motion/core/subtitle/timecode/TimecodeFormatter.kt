package com.motion.core.subtitle.timecode

import java.util.Locale

/**
 * Formats millisecond values into subtitle timestamp strings.
 *
 * Supported layouts:
 *  - [Format.SRT]:   `00:00:01,500`
 *  - [Format.VTT]:   `00:00:01.500`
 *  - [Format.ASS]:   `0:00:01.50`
 */
object TimecodeFormatter {

    enum class Format(val separator: Char, val fractionDigits: Int, val hoursAlways: Boolean) {
        SRT(separator = ',', fractionDigits = 3, hoursAlways = true),
        VTT(separator = '.', fractionDigits = 3, hoursAlways = true),
        ASS(separator = '.', fractionDigits = 2, hoursAlways = false),
    }

    /**
     * Converts [timeMs] (>= 0) into the requested [format]. Values that exceed
     * 99 hours are clamped — every subtitle format carries two-digit hours.
     */
    fun format(timeMs: Long, format: Format): String {
        val ms = timeMs.coerceAtLeast(0)
        var totalSeconds = ms / 1000L
        val millis = (ms % 1000L).toInt()
        var seconds = totalSeconds % 60L
        totalSeconds /= 60L
        var minutes = totalSeconds % 60L
        val hours = totalSeconds / 60L

        if (hours > 99) {
            val overflowHours = hours - 99
            // Roll overflow back into minutes so timestamps stay 2-digit.
            minutes += overflowHours * 60L
            val cappedHours = 99L
            return render(cappedHours, minutes, seconds, millis, format)
        }
        return render(hours, minutes, seconds, millis, format)
    }

    private fun render(
        hours: Long,
        minutes: Long,
        seconds: Long,
        fraction: Int,
        format: Format,
    ): String {
        val fractionStr = when (format.fractionDigits) {
            3 -> "%03d".format(fraction)
            2 -> "%02d".format(fraction / 10)
            else -> fraction.toString()
        }
        val hh = if (format.hoursAlways) "%02d".format(hours) else hours.toString()
        return String.format(
            Locale.US,
            "%s:%02d:%02d%c%s",
            hh,
            minutes,
            seconds,
            format.separator,
            fractionStr,
        )
    }
}
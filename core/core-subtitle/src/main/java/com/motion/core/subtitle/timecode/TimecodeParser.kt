package com.motion.core.subtitle.timecode

/**
 * Parses subtitle timestamps (`00:00:01,500`, `00:00:01.500`, `0:00:01.50`)
 * into milliseconds. Returns [null] when the text is not a timestamp.
 */
object TimecodeParser {

    private val TIMESTAMP =
        Regex("""^\s*(\d{1,2}):(\d{1,2}):(\d{1,2})(?:([,.])(\d{1,3}))?\s*$""")

    fun parse(input: String): Long? {
        val match = TIMESTAMP.matchEntire(input) ?: return null
        val hours = match.groupValues[1].toLongOrNull() ?: return null
        val minutes = match.groupValues[2].toLongOrNull() ?: return null
        val seconds = match.groupValues[3].toLongOrNull() ?: return null
        val fractionDigits = match.groupValues[5]

        if (minutes > 59 || seconds > 59) return null

        val fractionMs = when {
            fractionDigits.isEmpty() -> 0L
            else -> {
                // Normalize "1", "50", "500" -> 100 / 500 / 500 ms
                val padded = fractionDigits.padEnd(3, '0').take(3)
                padded.toLong()
            }
        }

        return hours * 3_600_000L + minutes * 60_000L + seconds * 1000L + fractionMs
    }
}
package com.motion.core.subtitle.parser

import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack

/**
 * Parses subtitle text into a [SubtitleTrack].
 *
 * A parser is given the raw, already-decoded file content. It should be
 * tolerant: skip malformed blocks instead of failing the whole file when
 * possible, and always report the [format] it claims to consume.
 */
interface SubtitleParser {
    val format: SubtitleFormat

    /**
     * @throws ParserException when the content is not usable at all.
     */
    fun parse(content: String): SubtitleTrack

    companion object {
        val SRT = SrtParser()
        val VTT = VttParser()
        val ASS = AssParser()
    }
}
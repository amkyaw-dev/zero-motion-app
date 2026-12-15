package com.motion.core.subtitle.operations

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleTrack

/**
 * Find & replace across cue text, with case-sensitivity and regex options.
 */
object SearchReplaceOperation {

    data class Query(
        val search: String,
        val replace: String = "",
        val caseSensitive: Boolean = false,
        val regex: Boolean = false,
    )

    data class Result(val track: SubtitleTrack, val replacements: Int)

    fun apply(track: SubtitleTrack, query: Query): Result {
        if (query.search.isEmpty()) return Result(track, 0)

        val flags = if (query.caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
        val pattern = if (query.regex) {
            Regex(query.search, flags)
        } else {
            Regex(Regex.escape(query.search), flags)
        }

        var replacements = 0
        val cues = track.cues.map { cue ->
            val updated = cue.copy(lines = cue.lines.map { line ->
                val replaced = pattern.replace(line) { match ->
                    replacements++
                    if (query.regex) {
                        match.groupValues.firstOrNull()?.let { raw ->
                            // Expand $1/$2 back-references for regex replaces.
                            expandBackReferences(query.replace, match.groupValues.drop(1))
                        } ?: query.replace
                    } else {
                        query.replace
                    }
                }
                replaced
            })
            if (updated == cue) cue else updated
        }

        return Result(SubtitleEditor.replaceAll(track, cues), replacements)
    }

    private fun expandBackReferences(template: String, groups: List<String>): String {
        var out = template
        groups.forEachIndexed { index, value ->
            out = out.replace("$${index + 1}", value)
        }
        return out
    }
}
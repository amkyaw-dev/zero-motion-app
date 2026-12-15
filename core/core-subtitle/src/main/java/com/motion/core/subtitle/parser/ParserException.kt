package com.motion.core.subtitle.parser

/**
 * Thrown by parsers when the input cannot be interpreted as the target format.
 *
 * @param lineNumber 1-based line in the source where parsing failed, or null.
 */
class ParserException(
    message: String,
    val lineNumber: Int? = null,
    cause: Throwable? = null,
) : Exception(
    if (lineNumber != null) "$message (line $lineNumber)" else message,
    cause,
)
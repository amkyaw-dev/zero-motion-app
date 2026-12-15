package com.motion.core.model

import kotlinx.serialization.Serializable

/**
 * A single keyframe on a [Property].
 *
 * @param timeMs position on the timeline in milliseconds.
 * @param value raw value at this keyframe, encoded per property type.
 * @param easing easing curve travelling *from* this keyframe to the next.
 */
@Serializable
data class Keyframe(
    val timeMs: Long,
    val value: Float,
    val easing: Easing = Easing.Linear,
    val hold: Boolean = false,
)
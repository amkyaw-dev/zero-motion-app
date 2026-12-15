package com.motion.core.animation

import com.motion.core.model.Keyframe

/**
 * A named collection of keyframes targeting one scalar channel (e.g.
 * "transform.positionX"). Higher-level than [com.motion.core.model.Property]:
 * it bundles a display name with the timeline and exposes evaluation.
 */
data class AnimationTrack(
    val id: String = "",
    val targetChannel: String = "",
    val name: String = "",
    val keyframes: List<Keyframe> = emptyList(),
    val baseline: Float = 0f,
    val enabled: Boolean = true,
) {
    val isAnimated: Boolean get() = keyframes.isNotEmpty()

    val durationMs: Long
        get() = if (keyframes.isEmpty()) 0L else (keyframes.maxOf { it.timeMs } - keyframes.minOf { it.timeMs })

    private val evaluator = KeyframeEvaluator()

    fun valueAt(timeMs: Long): Float = evaluator.evaluate(keyframes, baseline, timeMs)

    fun withKeyframes(kfs: List<Keyframe>): AnimationTrack = copy(keyframes = kfs.sortedBy { it.timeMs })
}
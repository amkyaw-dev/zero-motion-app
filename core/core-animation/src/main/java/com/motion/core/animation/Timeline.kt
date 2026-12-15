package com.motion.core.animation

/**
 * Playback clock for the editor and preview.
 *
 * @param durationMs total timeline length.
 * @param fps frames per second used to convert between frames and milliseconds.
 */
data class Timeline(
    val durationMs: Long,
    val fps: Float = 30f,
) {
    enum class LoopMode { None, Loop, PingPong }

    var positionMs: Long = 0L
        private set
    var playing: Boolean = false
        private set
    var loopMode: LoopMode = LoopMode.None
        private set

    /** True when we played forward and are now going back (PingPong mode). */
    private var playingBackward = false

    val currentFrame: Long get() = (positionMs * fps / 1000f).toLong()
    val frameRateMilliseconds: Long get() = (1000f / fps).toLong()
    val progress: Float get() = if (durationMs <= 0) 0f else (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)

    fun play(loop: LoopMode = LoopMode.None) {
        playing = true
        loopMode = loop
    }

    fun pause() {
        playing = false
    }

    fun togglePlay(): Boolean {
        playing = !playing
        return playing
    }

    fun stop() {
        playing = false
        positionMs = 0
        playingBackward = false
    }

    fun scrub(positionMs: Long) {
        this.positionMs = positionMs.coerceIn(0, durationMs)
    }

    /** Advances the clock by [deltaMs]; returns whether the head moved. */
    fun advance(deltaMs: Long): Boolean {
        if (!playing || durationMs <= 0) return false
        var next = positionMs + if (playingBackward) -deltaMs else deltaMs
        when {
            next >= durationMs -> when (loopMode) {
                LoopMode.None -> {
                    positionMs = durationMs; playing = false
                }
                LoopMode.Loop -> {
                    next %= durationMs; positionMs = next
                }
                LoopMode.PingPong -> {
                    playingBackward = true
                    positionMs = durationMs
                }
            }
            next <= 0 && playingBackward -> when (loopMode) {
                LoopMode.PingPong -> {
                    playingBackward = false
                    positionMs = 0
                }
                else -> {
                    positionMs = 0; playing = false
                }
            }
            else -> positionMs = next.coerceIn(0, durationMs)
        }
        return true
    }
}
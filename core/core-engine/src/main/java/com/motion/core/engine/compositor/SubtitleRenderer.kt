package com.motion.core.engine.compositor

import com.motion.core.engine.gl.GLTexture
import com.motion.core.engine.subtitle.SubtitleLayoutEngine
import com.motion.core.engine.subtitle.SubtitleTextureCache
import com.motion.core.model.SubtitleTrack
import java.util.LinkedHashMap

/**
 * Renders the active cue of a [SubtitleTrack] as a textured quad.
 *
 * The cue bitmap (fill + outline + shadow already baked by
 * [SubtitleTextureCache]) is uploaded once and cached per (content, style,
 * render scale); each frame only re-draws at the position computed by
 * [SubtitleLayoutEngine].
 */
class SubtitleRenderer(
    private val layoutEngine: SubtitleLayoutEngine = SubtitleLayoutEngine(),
    private val textureCache: SubtitleTextureCache = SubtitleTextureCache(),
) {
    private val quadProgram = LayerShaderProgram()
    private val glTextures = LinkedHashMap<String, GLTexture>(32)

    fun render(track: SubtitleTrack, timeMs: Long, width: Int, height: Int, projection: FloatArray) {
        if (!track.enabled) return
        val cue = track.cueAt(timeMs) ?: return

        val style = track.style
        val scale = (width / 1920f).coerceAtLeast(0.5f) * 1.5f
        val maxWidthPx = width * 0.88f

        val bitmap = textureCache.get(cue, style, maxWidthPx, scale)
        val key = buildKey(cue, style, width, scale)
        val texture = glTextures[key] ?: GLTexture.fromBitmap(bitmap.bitmap).also { glTextures[key] = it }

        val layout = layoutEngine.layout(cue, style, maxWidthPx, height.toFloat())
        val box = layout.box

        val drawWidth = texture.width / scale
        val drawHeight = texture.height / scale
        // Center the rendered bitmap horizontally over the measured box.
        val x = box.x + (box.width - drawWidth) / 2f
        val y = box.y + (box.height - drawHeight) / 2f

        quadProgram.draw(
            texture = texture,
            projection = projection,
            transformMatrix = MatrixUtil.modelMatrix(x, y, drawWidth, drawHeight, 0f, 0f, 0f),
            bounds = floatArrayOf(0f, 0f, width.toFloat(), height.toFloat()),
            opacity = 1f,
        )
    }

    fun invalidate() {
        glTextures.values.forEach { it.delete() }
        glTextures.clear()
        textureCache.invalidateAll()
    }

    fun release() {
        invalidate()
        quadProgram.release()
    }

    private fun buildKey(
        cue: com.motion.core.model.SubtitleCue,
        style: com.motion.core.model.SubtitleStyle,
        width: Int,
        scale: Float,
    ): String = cue.lines.joinToString("|") + "@" + style.fillColor + "@" + style.outlineWidth + "@" + width + "@" + scale.toInt()
}
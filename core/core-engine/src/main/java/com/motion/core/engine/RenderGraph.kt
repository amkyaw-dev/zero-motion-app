package com.motion.core.engine

import android.opengl.GLES30
import com.motion.core.engine.gl.GLFramebuffer
import com.motion.core.engine.gl.GLProgram
import com.motion.core.engine.gl.GLTexture
import com.motion.core.engine.gl.shaders.Shaders
import com.motion.core.model.Effect
import com.motion.core.model.EffectType
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Chains effect passes over a rendered layer. Each effect renders the previous
 * result into a fresh offscreen target using the matching shader; the final
 * pass becomes the texture the layer compositor draws.
 */
class RenderGraph {

    private val passes = object : HashMap<PassType, GLProgram>() {
        init {
            put(PassType.Blur, GLProgram.link(Shaders.FULLSCREEN_VERTEX, Shaders.BLUR_FRAGMENT))
            put(PassType.Color, GLProgram.link(Shaders.FULLSCREEN_VERTEX, Shaders.COLOR_ADJUST_FRAGMENT))
            put(PassType.Glow, GLProgram.link(Shaders.FULLSCREEN_VERTEX, Shaders.GLOW_FRAGMENT))
        }
    }

    fun applyEffects(input: GLTexture, effects: List<Effect>, width: Int, height: Int): GLTexture {
        var current = input
        for (effect in effects) {
            if (!effect.enabled) continue
            current = when (effect.type) {
                EffectType.Blur -> blurPass(current, width, height, effect.intensity)
                EffectType.ColorAdjust -> colorPass(current, width, height, effect)
                EffectType.Glow -> glowPass(current, width, height, effect.intensity)
                else -> current
            }
        }
        return current
    }

    fun release() {
        passes.values.forEach { it.delete() }
        passes.clear()
    }

    private fun blurPass(input: GLTexture, width: Int, height: Int, radius: Float): GLTexture {
        val program = passes.getValue(PassType.Blur)
        val horizontal = GLFramebuffer.create(width, height)
        val vertical = GLFramebuffer.create(width, height)
        drawPass(program, input, horizontal, floatArrayOf(1f, 0f), radius, width, height)
        drawPass(program, horizontal.colorTexture, vertical, floatArrayOf(0f, 1f), radius, width, height)
        return vertical.colorTexture
    }

    private fun colorPass(input: GLTexture, width: Int, height: Int, effect: Effect): GLTexture {
        val program = passes.getValue(PassType.Color)
        val target = GLFramebuffer.create(width, height)
        target.bind()
        program.use()
        program.setUniform("u_texture", 0)
        program.setUniform("u_brightness", effect.param("brightness"))
        program.setUniform("u_contrast", effect.param("contrast"))
        program.setUniform("u_saturation", effect.param("saturation"))
        program.setUniform("u_hue", effect.param("hue"))
        input.bind(0)
        drawFullscreenQuad()
        return target.colorTexture
    }

    private fun glowPass(input: GLTexture, width: Int, height: Int, intensity: Float): GLTexture {
        val bloom = blurPass(input, width, height, 6f)
        val program = passes.getValue(PassType.Glow)
        val target = GLFramebuffer.create(width, height)
        target.bind()
        program.use()
        program.setUniform("u_baseTexture", 0)
        program.setUniform("u_bloomTexture", 1)
        program.setUniform("u_intensity", intensity)
        input.bind(0)
        bloom.bind(1)
        drawFullscreenQuad()
        return target.colorTexture
    }

    private fun drawPass(
        program: GLProgram,
        input: GLTexture,
        target: GLFramebuffer,
        direction: FloatArray,
        radius: Float,
        width: Int,
        height: Int,
    ) {
        target.bind()
        program.use()
        program.setUniform("u_texture", 0)
        program.setUniform("u_direction", direction[0], direction[1])
        program.setUniform("u_radius", radius)
        program.setUniform("u_texelWidth", 1f / width)
        program.setUniform("u_texelHeight", 1f / height)
        input.bind(0)
        drawFullscreenQuad()
    }

    private fun drawFullscreenQuad() {
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 8, QUAD)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
    }

    private enum class PassType { Blur, Color, Glow }

    private companion object {
        val QUAD: java.nio.FloatBuffer = ByteBuffer.allocateDirect(4 * 4 * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
                position(0)
            }
    }
}
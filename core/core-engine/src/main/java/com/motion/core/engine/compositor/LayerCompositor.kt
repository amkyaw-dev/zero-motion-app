package com.motion.core.engine.compositor

import android.opengl.GLES30
import com.motion.core.engine.RenderContext
import com.motion.core.engine.RenderGraph
import com.motion.core.engine.gl.GLFramebuffer
import com.motion.core.engine.gl.GLProgram
import com.motion.core.engine.gl.GLTexture
import com.motion.core.engine.gl.shaders.Shaders
import com.motion.core.model.ImageLayer
import com.motion.core.model.Layer
import com.motion.core.model.NullLayer
import com.motion.core.model.ShapeLayer
import com.motion.core.model.VideoLayer
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Renders one [Layer] into the current [RenderContext] target.
 */
class LayerCompositor(
    private val renderGraph: RenderGraph = RenderGraph(),
    private val maskRenderer: MaskRenderer = MaskRenderer(),
) {
    private val maskedProgram = GLProgram.link(Shaders.FULLSCREEN_VERTEX, Shaders.MASKED_FRAGMENT)

    /**
     * [textureFor] returns the layer's source texture (image/video) or null for
     * layers that have no direct source (text, shapes, null).
     */
    fun drawLayer(
        context: RenderContext,
        layer: Layer,
        timeMs: Long,
        textureFor: (Layer, Long) -> GLTexture?,
    ) {
        if (layer is NullLayer) return
        val transform = layer.transform
        val width = layerWidth(layer, context)
        val height = layerHeight(layer, context)

        val source = textureFor(layer, timeMs) ?: return
        val anchorX = transform.anchorX.value
        val anchorY = transform.anchorY.value
        val model = MatrixUtil.fromTransform(transform, timeMs, anchorX, anchorY)

        val effects = layer.effects
        val original = if (effects.isNotEmpty()) renderGraph.applyEffects(source, effects, width, height) else source

        var toDraw = original
        if (layer.masks.isNotEmpty()) {
            toDraw = applyMask(original, layer, width, height)
        }

        quadShader.draw(
            texture = toDraw,
            projection = context.projection,
            transformMatrix = model,
            bounds = floatArrayOf(0f, 0f, width.toFloat(), height.toFloat()),
            opacity = layer.opacityAt(timeMs),
        )
    }

    private fun applyMask(source: GLTexture, layer: Layer, width: Int, height: Int): GLTexture {
        val alphaMask = GLFramebuffer.create(width, height)
        alphaMask.bind()
        maskedProgram.use()
        maskedProgram.setUniform("u_texture", 0)
        maskedProgram.setUniform("u_mask", 1)
        source.bind(0)
        maskRenderer.render(layer.masks, width, height).bind(1)
        drawFullscreenQuad()
        return alphaMask.colorTexture
    }

    private fun drawFullscreenQuad() {
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 8, FULL_QUAD)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
    }

    private fun layerWidth(layer: Layer, context: RenderContext): Int = when (layer) {
        is ImageLayer -> layer.sourceWidth.takeIf { it > 0 } ?: context.viewportWidth
        is VideoLayer -> layer.sourceWidth.takeIf { it > 0 } ?: context.viewportWidth
        is ShapeLayer -> layer.width.toInt().takeIf { it > 0 } ?: context.viewportWidth
        else -> context.viewportWidth
    }

    private fun layerHeight(layer: Layer, context: RenderContext): Int = when (layer) {
        is ImageLayer -> layer.sourceHeight.takeIf { it > 0 } ?: context.viewportHeight
        is VideoLayer -> layer.sourceHeight.takeIf { it > 0 } ?: context.viewportHeight
        is ShapeLayer -> layer.height.toInt().takeIf { it > 0 } ?: context.viewportHeight
        else -> context.viewportHeight
    }

    fun release() {
        maskedProgram.delete()
        maskRenderer.release()
        renderGraph.release()
        quadShader.release()
    }

    private val quadShader = LayerShaderProgram()

    private companion object {
        val FULL_QUAD: java.nio.FloatBuffer = ByteBuffer.allocateDirect(4 * 4 * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
                position(0)
            }
    }
}
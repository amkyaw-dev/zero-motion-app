package com.motion.core.engine

import android.opengl.GLES30
import com.motion.core.engine.compositor.LayerCompositor
import com.motion.core.engine.compositor.SubtitleRenderer
import com.motion.core.engine.gl.GLTexture
import com.motion.core.model.Composition
import com.motion.core.model.Layer

/**
 * Renders a whole [Composition] at a point in [Timeline] time: background,
 * every layer (respecting layer order), then the subtitle track.
 *
 * Texture sources are resolved through [LayerTextureResolver]; the same hook
 * feeds both the editor preview and the burn-in exporter.
 */
class CompositionRenderer(
    private val layerCompositor: LayerCompositor = LayerCompositor(),
    private val subtitleRenderer: SubtitleRenderer = SubtitleRenderer(),
) {

    fun interface LayerTextureResolver {
        fun textureFor(layer: Layer, timeMs: Long): GLTexture?
    }

    fun render(
        composition: Composition,
        timeMs: Long,
        target: RenderTarget,
        resolver: LayerTextureResolver,
    ) {
        val context = RenderContext(target, RenderContext.ortho(target.width, target.height))
        context.beginFrame()

        for (layer in composition.layers) {
            if (!layer.isActiveAt(timeMs)) continue
            layerCompositor.drawLayer(
                context = context,
                layer = layer,
                timeMs = timeMs,
                textureFor = { candidate, t -> resolver.textureFor(candidate, t) },
            )
        }

        if (composition.subtitleTrack.enabled) {
            subtitleRenderer.render(
                composition.subtitleTrack,
                timeMs,
                target.width,
                target.height,
                context.projection,
            )
        }
    }

    fun release() {
        layerCompositor.release()
        subtitleRenderer.release()
    }
}
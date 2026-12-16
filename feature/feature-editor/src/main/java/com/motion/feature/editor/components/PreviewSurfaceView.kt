package com.motion.feature.editor.components

import android.content.Context
import android.graphics.BitmapFactory
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.motion.core.engine.CompositionRenderer
import com.motion.core.engine.RenderTarget
import com.motion.core.engine.TextureLoader
import com.motion.core.engine.gl.GLTexture
import com.motion.core.model.Composition
import com.motion.core.model.ImageLayer
import com.motion.core.model.Layer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * OpenGL ES 3.0 preview surface. Hosts [CompositionRenderer] on its own render
 * thread, so the GPU path stays independent from the Compose frame clock.
 *
 * The compositor needs a texture per layer; image layers resolve their asset
 * (or the bundled sample), while vector and text layers are only drawn by the
 * CPU preview, which is why this view is opt-in.
 */
class PreviewSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : GLSurfaceView(context, attrs) {

    private val scene = Scene()

    init {
        setEGLContextClientVersion(3)
        preserveEGLContextOnPause = true
        setRenderer(SceneRenderer(context.applicationContext, scene))
        renderMode = RENDERMODE_WHEN_DIRTY
    }

    fun submit(composition: Composition, playheadMs: Long) {
        scene.composition = composition
        scene.playheadMs = playheadMs
        requestRender()
    }

    private class Scene {
        @Volatile
        var composition: Composition? = null

        @Volatile
        var playheadMs: Long = 0L
    }

    private class SceneRenderer(
        private val context: Context,
        private val scene: Scene,
    ) : Renderer {

        private val compositionRenderer = CompositionRenderer()
        private val textureLoader = TextureLoader()
        private var sampleTexture: GLTexture? = null
        private var width = 1
        private var height = 1

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) = Unit

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            this.width = width.coerceAtLeast(1)
            this.height = height.coerceAtLeast(1)
        }

        override fun onDrawFrame(gl: GL10?) {
            val composition = scene.composition ?: return
            runCatching {
                compositionRenderer.render(
                    composition = composition,
                    timeMs = scene.playheadMs,
                    target = RenderTarget.Screen(width, height),
                    resolver = { layer, _ -> textureFor(layer) },
                )
            }
        }

        private fun textureFor(layer: Layer): GLTexture? {
            if (layer !is ImageLayer) return null
            sampleTexture?.let { return it }
            return runCatching {
                val bitmap = context.assets.open(SAMPLE_ASSET).use(BitmapFactory::decodeStream)
                textureLoader.load(SAMPLE_ASSET, bitmap).also { sampleTexture = it }
            }.getOrNull()
        }

        private companion object {
            const val SAMPLE_ASSET = "sample.jpg"
        }
    }
}

/** Compose host for [PreviewSurfaceView]. */
@Composable
fun PreviewSurfaceView(
    composition: Composition,
    playheadMs: Long,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val surface = remember { PreviewSurfaceView(context) }

    AndroidView(
        factory = { surface },
        modifier = modifier,
        update = { view -> view.submit(composition, playheadMs) },
    )

    DisposableEffect(surface) {
        onDispose { surface.onPause() }
    }
}

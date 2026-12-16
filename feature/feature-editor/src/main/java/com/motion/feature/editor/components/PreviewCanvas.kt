package com.motion.feature.editor.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motion.core.model.Composition
import com.motion.core.model.ImageLayer
import com.motion.core.model.Layer
import com.motion.core.model.NullLayer
import com.motion.core.model.ShapeLayer
import com.motion.core.model.ShapeType
import com.motion.core.model.TextLayer
import com.motion.core.media.VideoDecoder
import com.motion.core.model.VideoLayer
import com.motion.feature.editor.AnimatableProperty
import com.motion.feature.editor.EditorIntent
import com.motion.feature.editor.EditorState
import com.motion.feature.editor.formatTimecode
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextLow
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Live composition preview. Draws every active layer (shapes, text, media
 * placeholders) with its keyframed transform, then overlays subtitles and the
 * selection gizmo. The GPU toggle swaps in the OpenGL surface renderer.
 */
@Composable
fun PreviewCanvas(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val composition = state.composition
    val measurer = rememberTextMeasurer()
    val bitmaps = rememberMediaBitmaps(state.layers, state.mediaPaths, state.playheadMs)

    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Ink700),
        contentAlignment = Alignment.Center,
    ) {
        if (composition == null) {
            Text("No composition", style = MaterialTheme.typography.labelMedium, color = TextMid)
            return@Box
        }

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(composition.width.toFloat() / composition.height.toFloat()),
        ) {
            if (state.useGpuPreview) {
                PreviewSurfaceView(
                    composition = composition,
                    playheadMs = state.playheadMs,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(composition.backgroundColor.toColor())
                    composition.layers.forEach { layer ->
                        if (layer.enabled && layer.isActiveAt(state.playheadMs)) {
                            drawLayer(layer, composition, state.playheadMs, measurer, bitmaps[layer.id])
                        }
                    }
                    if (state.showSafeFrame) drawSafeFrame()
                }
            }

            SubtitleOverlay(
                cue = state.activeCue,
                style = state.subtitleStyle,
                modifier = Modifier.fillMaxSize(),
                fontSize = (composition.height * 0.045f / 8f).coerceIn(11f, 26f).sp,
            )

            val selected = state.selectedLayer
            if (selected != null && selected.enabled) {
                TransformGizmo(
                    layer = selected,
                    composition = composition,
                    playheadMs = state.playheadMs,
                    modifier = Modifier.fillMaxSize(),
                    onTransform = { dx, dy, zoom, rotation ->
                        onIntent(
                            EditorIntent.NudgeTransform(
                                layerId = selected.id,
                                dx = dx,
                                dy = dy,
                                scaleFactor = zoom,
                                rotationDelta = rotation,
                            ),
                        )
                    },
                )
            }

            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreviewBadge(formatTimecode(state.playheadMs), Cyan400)
                PreviewBadge("${composition.width}×${composition.height}", TextMid)
                PreviewBadge(if (state.useGpuPreview) "GPU" else "CPU", if (state.useGpuPreview) Violet400 else TextLow)
            }
        }
    }
}

@Composable
private fun PreviewBadge(text: String, tint: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xB3000000))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

private fun DrawScope.drawLayer(
    layer: Layer,
    composition: Composition,
    timeMs: Long,
    measurer: androidx.compose.ui.text.TextMeasurer,
    bitmap: ImageBitmap?,
) {
    val scale = size.width / composition.width.toFloat()
    val box = layer.boundsAt(timeMs, composition)
    val alpha = box.opacity.coerceIn(0f, 1f)
    if (alpha <= 0.01f) return

    val center = Offset(box.centerX * scale, box.centerY * scale)
    val bounds = Size(box.width.coerceAtLeast(1f) * scale, box.height.coerceAtLeast(1f) * scale)
    val topLeft = Offset(center.x - bounds.width / 2f, center.y - bounds.height / 2f)

    rotate(degrees = box.rotation, pivot = center) {
        when (layer) {
            is ShapeLayer -> drawShape(layer, topLeft, bounds, alpha)
            is TextLayer -> drawTextLayer(layer, center, scale, alpha, measurer)
            is ImageLayer -> drawMedia(bitmap, topLeft, bounds, alpha, "IMAGE")
            is VideoLayer -> drawMedia(bitmap, topLeft, bounds, alpha, "VIDEO")
            is NullLayer -> drawNullMarker(center, alpha)
        }
    }
}

private fun DrawScope.drawShape(layer: ShapeLayer, topLeft: Offset, bounds: Size, alpha: Float) {
    val fill = layer.fillColor.toColor().copy(alpha = alpha)
    val stroke = layer.strokeColor.toColor().copy(alpha = alpha)
    val radius = layer.radius.coerceAtLeast(0f) * (bounds.width / layer.width.coerceAtLeast(1f))
    when (layer.shape) {
        ShapeType.Rectangle -> drawRoundRect(
            color = fill,
            topLeft = topLeft,
            size = bounds,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
        )
        ShapeType.Ellipse -> drawOval(color = fill, topLeft = topLeft, size = bounds)
        ShapeType.Triangle, ShapeType.Star, ShapeType.Hexagon, ShapeType.Line -> {
            val path = Path().apply {
                when (layer.shape) {
                    ShapeType.Triangle -> {
                        moveTo(topLeft.x + bounds.width / 2f, topLeft.y)
                        lineTo(topLeft.x + bounds.width, topLeft.y + bounds.height)
                        lineTo(topLeft.x, topLeft.y + bounds.height)
                    }
                    ShapeType.Star -> starPath(this, topLeft, bounds)
                    ShapeType.Hexagon -> hexagonPath(this, topLeft, bounds)
                    ShapeType.Line -> {
                        moveTo(topLeft.x, topLeft.y + bounds.height / 2f)
                        lineTo(topLeft.x + bounds.width, topLeft.y + bounds.height / 2f)
                    }
                    else -> Unit
                }
                close()
            }
            if (layer.shape == ShapeType.Line) {
                drawPath(path, color = stroke, style = Stroke(width = layer.strokeWidth.coerceAtLeast(2f)))
            } else {
                drawPath(path, color = fill)
            }
        }
    }
    if (layer.strokeWidth > 0f && layer.shape != ShapeType.Line) {
        drawRect(
            color = stroke,
            topLeft = topLeft,
            size = bounds,
            style = Stroke(width = layer.strokeWidth),
        )
    }
}

private fun DrawScope.drawTextLayer(
    layer: TextLayer,
    center: Offset,
    scale: Float,
    alpha: Float,
    measurer: androidx.compose.ui.text.TextMeasurer,
) {
    val style = TextStyle(
        color = layer.fillColor.toColor().copy(alpha = alpha),
        fontSize = (layer.fontSize * scale).coerceAtLeast(1f).toSp(),
        fontWeight = FontWeight(layer.fontWeight.coerceIn(100, 900)),
        letterSpacing = layer.letterSpacing.sp,
        textAlign = TextAlign.Center,
    )
    val text = layer.text.ifEmpty { " " }
    val layout = measurer.measure(text = text, style = style)
    if (layer.strokeWidth > 0f) {
        val outlineStyle = style.copy(color = layer.strokeColor.toColor().copy(alpha = alpha))
        val outline = measurer.measure(text = text, style = outlineStyle)
        listOf(-1f to 0f, 1f to 0f, 0f to -1f, 0f to 1f).forEach { (dx, dy) ->
            drawText(
                textLayoutResult = outline,
                topLeft = Offset(
                    center.x - outline.size.width / 2f + dx,
                    center.y - outline.size.height / 2f + dy,
                ),
            )
        }
    }
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f),
    )
}

private fun DrawScope.drawMedia(
    bitmap: ImageBitmap?,
    topLeft: Offset,
    bounds: Size,
    alpha: Float,
    label: String,
) {
    if (bitmap == null) {
        drawMediaPlaceholder(topLeft, bounds, alpha, label)
        return
    }
    drawImage(
        image = bitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bitmap.width, bitmap.height),
        dstOffset = IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()),
        dstSize = IntSize(
            bounds.width.roundToInt().coerceAtLeast(1),
            bounds.height.roundToInt().coerceAtLeast(1),
        ),
        alpha = alpha,
    )
}

private val Layer.mediaAssetId: String?
    get() = when (this) {
        is ImageLayer -> assetId
        is VideoLayer -> assetId
        else -> null
    }

/**
 * Decodes the bitmap each image layer needs, and the frame a video layer shows
 * at the playhead (bucketed to 100 ms so scrubbing does not thrash the decoder).
 */
@Composable
private fun rememberMediaBitmaps(
    layers: List<Layer>,
    mediaPaths: Map<String, String>,
    playheadMs: Long,
): Map<String, ImageBitmap> {
    val context = LocalContext.current
    val videoDecoder = remember { VideoDecoder(context) }
    val bucket = playheadMs / 100L
    val result = mutableMapOf<String, ImageBitmap>()

    layers.forEach { layer ->
        val path = layer.mediaAssetId?.let(mediaPaths::get) ?: return@forEach
        when (layer) {
            is ImageLayer -> {
                val image by produceState<ImageBitmap?>(initialValue = null, path) {
                    value = withContext(Dispatchers.IO) {
                        BitmapFactory.decodeFile(path)?.asImageBitmap()
                    }
                }
                image?.let { result[layer.id] = it }
            }
            is VideoLayer -> {
                val frame by produceState<ImageBitmap?>(initialValue = null, path, bucket) {
                    value = withContext(Dispatchers.IO) {
                        videoDecoder.decodeFrame(layer, playheadMs) {
                            Uri.fromFile(File(path))
                        }?.asImageBitmap()
                    }
                }
                frame?.let { result[layer.id] = it }
            }
            else -> Unit
        }
    }
    return result
}

private fun DrawScope.drawMediaPlaceholder(topLeft: Offset, bounds: Size, alpha: Float, label: String) {
    drawRect(color = Color(0xFF262A3C).copy(alpha = alpha), topLeft = topLeft, size = bounds)
    drawRect(
        color = Color(0xFF3FE0C5).copy(alpha = alpha * 0.7f),
        topLeft = topLeft,
        size = bounds,
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
        ),
    )
    drawLine(
        color = Color(0xFF3A3F55).copy(alpha = alpha),
        start = topLeft,
        end = Offset(topLeft.x + bounds.width, topLeft.y + bounds.height),
        strokeWidth = 1.dp.toPx(),
    )
    drawLine(
        color = Color(0xFF3A3F55).copy(alpha = alpha),
        start = Offset(topLeft.x + bounds.width, topLeft.y),
        end = Offset(topLeft.x, topLeft.y + bounds.height),
        strokeWidth = 1.dp.toPx(),
    )
    if (bounds.width > 90f) {
        drawContext.canvas.nativeCanvas.drawText(
            label,
            topLeft.x + 8f,
            topLeft.y + 20f,
            android.graphics.Paint().apply {
                color = android.graphics.Color.argb((alpha * 200).toInt(), 160, 170, 200)
                textSize = 11.dp.toPx()
                isAntiAlias = true
            },
        )
    }
}

private fun DrawScope.drawNullMarker(center: Offset, alpha: Float) {
    val arm = 12.dp.toPx()
    val color = Color(0xFF9784FF).copy(alpha = alpha)
    drawLine(color, Offset(center.x - arm, center.y), Offset(center.x + arm, center.y), 1.5.dp.toPx())
    drawLine(color, Offset(center.x, center.y - arm), Offset(center.x, center.y + arm), 1.5.dp.toPx())
    drawCircle(color, radius = 4.dp.toPx(), center = center, style = Stroke(1.5.dp.toPx()))
}

private fun DrawScope.drawSafeFrame() {
    val color = Color(0x33FFFFFF)
    val third = 1f / 3f
    listOf(third, third * 2f).forEach { fraction ->
        drawLine(color, Offset(size.width * fraction, 0f), Offset(size.width * fraction, size.height), 1f)
        drawLine(color, Offset(0f, size.height * fraction), Offset(size.width, size.height * fraction), 1f)
    }
}

private fun starPath(path: Path, topLeft: Offset, bounds: Size) {
    val center = Offset(topLeft.x + bounds.width / 2f, topLeft.y + bounds.height / 2f)
    val outer = minOf(bounds.width, bounds.height) / 2f
    val inner = outer * 0.45f
    repeat(10) { index ->
        val radius = if (index % 2 == 0) outer else inner
        val angle = Math.toRadians(-90.0 + index * 36.0)
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
}

private fun hexagonPath(path: Path, topLeft: Offset, bounds: Size) {
    val center = Offset(topLeft.x + bounds.width / 2f, topLeft.y + bounds.height / 2f)
    val radius = minOf(bounds.width, bounds.height) / 2f
    repeat(6) { index ->
        val angle = Math.toRadians(index * 60.0)
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
}

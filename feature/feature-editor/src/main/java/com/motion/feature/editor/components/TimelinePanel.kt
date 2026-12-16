package com.motion.feature.editor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.motion.core.model.Layer
import com.motion.core.model.LayerType
import com.motion.feature.editor.EditorIntent
import com.motion.feature.editor.EditorState
import com.motion.feature.editor.formatTimecode
import com.motion.ui.components.MotionIcon
import com.motion.ui.theme.Black900
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Transport controls plus a zoomable ruler. Each lane is one layer, tap or drag
 * anywhere on the ruler to scrub the playhead.
 */
@Composable
fun TimelinePanel(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val duration = state.durationMs
    val layers = state.layers

    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TransportIcon(Icons.Rounded.SkipPrevious, "Go to start") { onIntent(EditorIntent.Seek(0L)) }
            TransportIcon(Icons.Rounded.KeyboardArrowLeft, "Previous frame") { onIntent(EditorIntent.StepFrames(-1)) }
            TransportIcon(
                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                description = if (state.isPlaying) "Pause" else "Play",
                tint = Cyan400,
            ) { onIntent(EditorIntent.TogglePlayback) }
            TransportIcon(Icons.Rounded.KeyboardArrowRight, "Next frame") { onIntent(EditorIntent.StepFrames(1)) }
            TransportIcon(Icons.Rounded.SkipNext, "Go to end") { onIntent(EditorIntent.Seek(duration)) }

            Text(
                text = formatTimecode(state.playheadMs),
                style = MaterialTheme.typography.labelLarge,
                color = TextHigh,
                modifier = Modifier.padding(start = 6.dp),
            )

            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
            ) {
                listOf(0.5f, 1f, 2f, 4f).forEach { zoom ->
                    ZoomChip(
                        label = if (zoom == zoom.roundToInt().toFloat()) "${zoom.roundToInt()}×" else "${zoom}×",
                        active = state.timelineZoom == zoom,
                    ) { onIntent(EditorIntent.SetZoom(zoom)) }
                }
            }
        }

        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            val contentWidth = maxWidth * state.timelineZoom
            val laneHeight = 20.dp
            val rulerHeight = 24.dp
            val canvasHeight = rulerHeight + laneHeight * max(layers.size, 1).coerceAtMost(8)

            Row(Modifier.horizontalScroll(rememberScrollState())) {
                Canvas(
                    Modifier
                        .width(contentWidth)
                        .height(canvasHeight)
                        .pointerInput(duration, contentWidth) {
                            detectTapGestures { offset ->
                                onIntent(EditorIntent.Seek(((offset.x / size.width) * duration).toLong()))
                            }
                        }
                        .pointerInput(duration, contentWidth) {
                            detectDragGestures { change, _ ->
                                onIntent(EditorIntent.Seek(((change.position.x / size.width) * duration).toLong()))
                            }
                        },
                ) {
                    drawRect(color = Ink800)
                    drawRuler(duration, rulerHeight.toPx())
                    drawLanes(layers, duration, state.selectedLayerId, rulerHeight.toPx(), laneHeight.toPx())
                    drawPlayhead(state.playheadMs, duration)
                }
            }
        }
    }
}

@Composable
private fun TransportIcon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color = TextHigh,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        MotionIcon(imageVector, description, tint = tint, size = 18)
    }
}

@Composable
private fun ZoomChip(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = if (active) Ink700 else Color.Transparent,
        onClick = onClick,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Violet400 else TextMid,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

private fun DrawScope.drawRuler(durationMs: Long, rulerHeight: Float) {
    drawRect(color = Ink700, size = Size(size.width, rulerHeight))
    val seconds = (durationMs / 1000f).coerceAtLeast(1f)
    val pxPerSecond = size.width / seconds
    val step = max(1, (72f / pxPerSecond).roundToInt())
    val paint = android.graphics.Paint().apply {
        color = android.graphics.Color.argb(150, 166, 169, 188)
        textSize = 9.dp.toPx()
        isAntiAlias = true
    }
    var second = 0
    while (second <= seconds) {
        val x = second * pxPerSecond
        val major = second % step == 0
        drawLine(
            color = Color(0x33FFFFFF),
            start = Offset(x, if (major) rulerHeight * 0.35f else rulerHeight * 0.6f),
            end = Offset(x, rulerHeight),
            strokeWidth = 1f,
        )
        if (major) {
            drawContext.canvas.nativeCanvas.drawText("${second}s", x + 3f, rulerHeight * 0.62f, paint)
        }
        second += 1
    }
    drawLine(Color(0x33FFFFFF), Offset(0f, rulerHeight), Offset(size.width, rulerHeight), 1f)
}

private fun DrawScope.drawLanes(
    layers: List<Layer>,
    durationMs: Long,
    selectedLayerId: String?,
    top: Float,
    laneHeight: Float,
) {
    layers.takeLast(8).forEachIndexed { index, layer ->
        val y = top + index * laneHeight + 3.dp.toPx()
        val barHeight = laneHeight - 6.dp.toPx()
        val startX = (layer.startTimeMs.toFloat() / durationMs) * size.width
        val width = (layer.durationMs.toFloat() / durationMs) * size.width
        val color = layer.type.laneColor().copy(alpha = if (layer.enabled) 0.85f else 0.3f)
        drawRoundRect(
            color = color,
            topLeft = Offset(startX, y),
            size = Size(width.coerceAtLeast(4f), barHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
        )
        if (layer.id == selectedLayerId) {
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(startX, y),
                size = Size(width.coerceAtLeast(4f), barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawPlayhead(playheadMs: Long, durationMs: Long) {
    val x = (playheadMs.toFloat() / durationMs) * size.width
    drawLine(color = Cyan400, start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = 2.dp.toPx())
    drawCircle(color = Cyan400, radius = 3.dp.toPx(), center = Offset(x, 3.dp.toPx()))
    drawRect(color = Black900, topLeft = Offset(0f, 0f), size = Size(0f, 0f))
}

private fun LayerType.laneColor(): Color = when (this) {
    LayerType.Shape -> Violet400
    LayerType.Text -> Cyan400
    LayerType.Image -> Color(0xFF6CECD6)
    LayerType.Video -> Color(0xFFFFB86B)
    LayerType.Null -> TextMid
}

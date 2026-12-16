package com.motion.feature.editor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.motion.core.model.Composition
import com.motion.core.model.ImageLayer
import com.motion.core.model.Layer
import com.motion.core.model.NullLayer
import com.motion.core.model.ShapeLayer
import com.motion.core.model.TextLayer
import com.motion.core.model.VideoLayer

/** Axis-aligned bounds of a layer at a point in time, in composition pixels. */
data class LayerBox(
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val height: Float,
    val rotation: Float,
    val opacity: Float,
)

fun Layer.boundsAt(timeMs: Long, composition: Composition): LayerBox {
    val transform = transform
    val width = when (this) {
        is ShapeLayer -> width
        is ImageLayer -> sourceWidth.takeIf { it > 0 }?.toFloat() ?: composition.width * 0.5f
        is VideoLayer -> sourceWidth.takeIf { it > 0 }?.toFloat() ?: composition.width * 0.5f
        is TextLayer -> text.split("\n").maxOfOrNull { it.length }?.times(fontSize * 0.55f) ?: fontSize * 4f
        is NullLayer -> 48f
    }
    val height = when (this) {
        is ShapeLayer -> height
        is ImageLayer -> sourceHeight.takeIf { it > 0 }?.toFloat() ?: composition.height * 0.5f
        is VideoLayer -> sourceHeight.takeIf { it > 0 }?.toFloat() ?: composition.height * 0.5f
        is TextLayer -> text.split("\n").size * fontSize * lineHeight
        is NullLayer -> 48f
    }
    return LayerBox(
        centerX = transform.positionX.valueAt(timeMs),
        centerY = transform.positionY.valueAt(timeMs),
        width = width * transform.scaleX.valueAt(timeMs),
        height = height * transform.scaleY.valueAt(timeMs),
        rotation = transform.rotation.valueAt(timeMs),
        opacity = transform.opacity.valueAt(timeMs),
    )
}

/**
 * Selection overlay: dashed bounds, corner handles and a rotation handle.
 * Drag moves the layer, pinch scales it, two-finger twist rotates it.
 */
@Composable
fun TransformGizmo(
    layer: Layer,
    composition: Composition,
    playheadMs: Long,
    modifier: Modifier = Modifier,
    onTransform: (dx: Float, dy: Float, scaleFactor: Float, rotationDelta: Float) -> Unit,
) {
    Canvas(
        modifier
            .fillMaxSize()
            .pointerInput(layer.id, composition.width, composition.height) {
                detectTransformGestures { _, pan, zoom, rotation ->
                    val scale = size.width / composition.width.toFloat()
                    if (scale > 0f) onTransform(pan.x / scale, pan.y / scale, zoom, rotation)
                }
            },
    ) {
        val scale = size.width / composition.width.toFloat()
        val box = layer.boundsAt(playheadMs, composition)
        val center = Offset(box.centerX * scale, box.centerY * scale)
        val bounds = Size(box.width * scale, box.height * scale)
        val topLeft = Offset(center.x - bounds.width / 2f, center.y - bounds.height / 2f)

        rotate(degrees = box.rotation, pivot = center) {
            drawRect(
                color = GizmoColor,
                topLeft = topLeft,
                size = bounds,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 6.dp.toPx())),
                ),
            )
            drawHandles(topLeft, bounds)
        }
    }
}

private val GizmoColor = Color(0xFF3FE0C5)

private fun DrawScope.drawHandles(topLeft: Offset, bounds: Size) {
    val radius = 4.dp.toPx()
    val corners = listOf(
        topLeft,
        Offset(topLeft.x + bounds.width, topLeft.y),
        Offset(topLeft.x, topLeft.y + bounds.height),
        Offset(topLeft.x + bounds.width, topLeft.y + bounds.height),
    )
    corners.forEach { corner ->
        drawCircle(color = Color(0xFF0B0C10), radius = radius, center = corner)
        drawCircle(color = GizmoColor, radius = radius, center = corner, style = Stroke(1.5.dp.toPx()))
    }
    val rotateHandle = Offset(topLeft.x + bounds.width / 2f, topLeft.y - 16.dp.toPx())
    drawLine(
        color = GizmoColor,
        start = Offset(topLeft.x + bounds.width / 2f, topLeft.y),
        end = rotateHandle,
        strokeWidth = 1.dp.toPx(),
    )
    drawCircle(color = GizmoColor, radius = radius, center = rotateHandle)
}

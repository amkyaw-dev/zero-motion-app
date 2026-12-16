package com.motion.feature.editor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motion.core.model.BlendMode
import com.motion.core.model.Composition
import com.motion.core.model.Layer
import com.motion.core.model.ShapeLayer
import com.motion.core.model.ShapeType
import com.motion.core.model.TextLayer
import com.motion.feature.editor.AnimatableProperty
import com.motion.feature.editor.EditorIntent
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.MotionSlider
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import kotlin.math.roundToInt

/** Inspector: identity, timing, blend mode, transform channels and type-specific props. */
@Composable
fun PropertiesPanel(
    layer: Layer?,
    composition: Composition?,
    playheadMs: Long,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (layer == null || composition == null) {
        EmptyHint("Select a layer to edit its properties.")
        return
    }

    val width = composition.width.toFloat()
    val height = composition.height.toFloat()

    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        var name by remember(layer.id) { mutableStateOf(layer.name) }
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                onIntent(EditorIntent.RenameLayer(layer.id, it))
            },
            label = { Text("Layer name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        SectionLabel("TIMING")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepButton("start −100") {
                onIntent(EditorIntent.SetLayerTiming(layer.id, (layer.startTimeMs - 100).coerceAtLeast(0), layer.durationMs))
            }
            StepButton("start +100") {
                onIntent(EditorIntent.SetLayerTiming(layer.id, layer.startTimeMs + 100, layer.durationMs))
            }
            StepButton("dur −100") {
                onIntent(EditorIntent.SetLayerTiming(layer.id, layer.startTimeMs, (layer.durationMs - 100).coerceAtLeast(100)))
            }
            StepButton("dur +100") {
                onIntent(EditorIntent.SetLayerTiming(layer.id, layer.startTimeMs, layer.durationMs + 100))
            }
        }

        SectionLabel("BLEND MODE")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(BlendMode.entries.toList()) { mode ->
                FilterChip(
                    selected = layer.blendMode == mode,
                    onClick = { onIntent(EditorIntent.SetBlendMode(layer.id, mode)) },
                    label = { Text(mode.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }

        SectionLabel("TRANSFORM")
        TransformRow(
            label = "Position X",
            value = layer.transform.positionX.valueAt(playheadMs),
            range = 0f..width,
            onValue = { onIntent(EditorIntent.SetPropertyValue(layer.id, AnimatableProperty.PositionX, it)) },
            onKeyframe = { onIntent(EditorIntent.SetKeyframe(layer.id, AnimatableProperty.PositionX, playheadMs, it)) },
        )
        TransformRow(
            label = "Position Y",
            value = layer.transform.positionY.valueAt(playheadMs),
            range = 0f..height,
            onValue = { onIntent(EditorIntent.SetPropertyValue(layer.id, AnimatableProperty.PositionY, it)) },
            onKeyframe = { onIntent(EditorIntent.SetKeyframe(layer.id, AnimatableProperty.PositionY, playheadMs, it)) },
        )
        TransformRow(
            label = "Scale X",
            value = layer.transform.scaleX.valueAt(playheadMs),
            range = 0.05f..4f,
            format = { "%.2f×".format(it) },
            onValue = { onIntent(EditorIntent.SetPropertyValue(layer.id, AnimatableProperty.ScaleX, it)) },
            onKeyframe = { onIntent(EditorIntent.SetKeyframe(layer.id, AnimatableProperty.ScaleX, playheadMs, it)) },
        )
        TransformRow(
            label = "Scale Y",
            value = layer.transform.scaleY.valueAt(playheadMs),
            range = 0.05f..4f,
            format = { "%.2f×".format(it) },
            onValue = { onIntent(EditorIntent.SetPropertyValue(layer.id, AnimatableProperty.ScaleY, it)) },
            onKeyframe = { onIntent(EditorIntent.SetKeyframe(layer.id, AnimatableProperty.ScaleY, playheadMs, it)) },
        )
        TransformRow(
            label = "Rotation",
            value = layer.transform.rotation.valueAt(playheadMs),
            range = -180f..180f,
            format = { "${it.roundToInt()}°" },
            onValue = { onIntent(EditorIntent.SetPropertyValue(layer.id, AnimatableProperty.Rotation, it)) },
            onKeyframe = { onIntent(EditorIntent.SetKeyframe(layer.id, AnimatableProperty.Rotation, playheadMs, it)) },
        )
        TransformRow(
            label = "Opacity",
            value = layer.transform.opacity.valueAt(playheadMs),
            range = 0f..1f,
            format = { "${(it * 100).roundToInt()}%" },
            onValue = { onIntent(EditorIntent.SetPropertyValue(layer.id, AnimatableProperty.Opacity, it)) },
            onKeyframe = { onIntent(EditorIntent.SetKeyframe(layer.id, AnimatableProperty.Opacity, playheadMs, it)) },
        )

        if (layer is TextLayer) {
            SectionLabel("TEXT")
            var text by remember(layer.id) { mutableStateOf(layer.text) }
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    onIntent(EditorIntent.UpdateText(layer.id, it))
                },
                label = { Text("Content") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            MotionSlider(
                label = "Font size",
                value = layer.fontSize,
                onValueChange = { onIntent(EditorIntent.UpdateTextStyle(layer.id, fontSize = it)) },
                valueRange = 12f..240f,
                format = { "${it.roundToInt()} px" },
            )
            MotionSlider(
                label = "Outline",
                value = layer.strokeWidth,
                onValueChange = { onIntent(EditorIntent.UpdateTextStyle(layer.id, strokeWidth = it)) },
                valueRange = 0f..12f,
                format = { "%.1f px".format(it) },
            )
            SectionLabel("FILL")
            PaletteRow(selected = layer.fillColor) { onIntent(EditorIntent.UpdateTextStyle(layer.id, fillColor = it)) }
        }

        if (layer is ShapeLayer) {
            SectionLabel("SHAPE")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ShapeType.entries.toList()) { type ->
                    FilterChip(
                        selected = layer.shape == type,
                        onClick = { onIntent(EditorIntent.UpdateShape(layer.id, shape = type)) },
                        label = { Text(type.name) },
                    )
                }
            }
            MotionSlider(
                label = "Width",
                value = layer.width,
                onValueChange = { onIntent(EditorIntent.UpdateShape(layer.id, width = it)) },
                valueRange = 20f..width,
                format = { "${it.roundToInt()}" },
            )
            MotionSlider(
                label = "Height",
                value = layer.height,
                onValueChange = { onIntent(EditorIntent.UpdateShape(layer.id, height = it)) },
                valueRange = 20f..height,
                format = { "${it.roundToInt()}" },
            )
            MotionSlider(
                label = "Corner radius",
                value = layer.radius,
                onValueChange = { onIntent(EditorIntent.UpdateShape(layer.id, radius = it)) },
                valueRange = 0f..200f,
                format = { "${it.roundToInt()}" },
            )
            SectionLabel("FILL")
            PaletteRow(selected = layer.fillColor) { onIntent(EditorIntent.UpdateShape(layer.id, fillColor = it)) }
        }
    }
}

@Composable
private fun TransformRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String = { it.roundToInt().toString() },
    onValue: (Float) -> Unit,
    onKeyframe: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        MotionSlider(
            label = label,
            value = value,
            onValueChange = onValue,
            valueRange = range,
            format = format,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onKeyframe(value) }, modifier = Modifier.size(34.dp)) {
            MotionIcon(Icons.Rounded.Timeline, "Add keyframe", tint = Violet400, size = 16)
        }
    }
}

@Composable
private fun StepButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = TextHigh,
        modifier = Modifier
            .clip(CircleShape)
            .background(Ink800)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = TextMid,
        modifier = Modifier.padding(top = 4.dp),
    )
}

private val Palette = listOf(
    0xFFFFFFFF, 0xFF7C5CFF, 0xFF3FE0C5, 0xFFFFB86B, 0xFFFF6B8A, 0xFF1E2130,
)

@Composable
private fun PaletteRow(selected: Long, onSelect: (Long) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Palette.forEach { color ->
            androidx.compose.foundation.layout.Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(color.argbColor())
                    .border(
                        width = if (color == selected) 2.dp else 1.dp,
                        color = if (color == selected) Violet400 else Ink700,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(color) },
            )
        }
    }
}

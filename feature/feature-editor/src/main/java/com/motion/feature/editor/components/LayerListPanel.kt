package com.motion.feature.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motion.core.model.Layer
import com.motion.core.model.LayerType
import com.motion.feature.editor.EditorIntent
import com.motion.feature.editor.formatTimecode
import com.motion.ui.components.MotionIcon
import com.motion.ui.theme.Amber400
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextLow
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400

/** Layer stack, topmost first, with visibility, order and delete controls. */
@Composable
fun LayerListPanel(
    layers: List<Layer>,
    selectedLayerId: String?,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (layers.isEmpty()) {
        EmptyHint("No layers yet — add one from the + button in the toolbar.")
        return
    }

    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        layers.asReversed().forEach { layer ->
            LayerRow(
                layer = layer,
                selected = layer.id == selectedLayerId,
                onClick = { onIntent(EditorIntent.SelectLayer(layer.id)) },
                onIntent = onIntent,
            )
        }
    }
}

@Composable
private fun LayerRow(
    layer: Layer,
    selected: Boolean,
    onClick: () -> Unit,
    onIntent: (EditorIntent) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Ink800 else Ink700,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MotionIcon(
                imageVector = layer.type.icon(),
                contentDescription = null,
                tint = if (selected) Violet400 else TextMid,
                size = 18,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = layer.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (layer.enabled) TextHigh else TextLow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${formatTimecode(layer.startTimeMs)} · ${layer.durationMs} ms" +
                        if (layer.effects.isNotEmpty()) " · ${layer.effects.size} FX" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMid,
                )
            }
            IconButton(onClick = { onIntent(EditorIntent.ToggleLayerEnabled(layer.id)) }, modifier = Modifier.size(30.dp)) {
                MotionIcon(
                    imageVector = if (layer.enabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = "Toggle visibility",
                    tint = if (layer.enabled) Cyan400 else TextLow,
                    size = 16,
                )
            }
            IconButton(onClick = { onIntent(EditorIntent.MoveLayer(layer.id, 1)) }, modifier = Modifier.size(30.dp)) {
                MotionIcon(Icons.Rounded.ArrowUpward, "Move up", tint = TextMid, size = 16)
            }
            IconButton(onClick = { onIntent(EditorIntent.MoveLayer(layer.id, -1)) }, modifier = Modifier.size(30.dp)) {
                MotionIcon(Icons.Rounded.ArrowDownward, "Move down", tint = TextMid, size = 16)
            }
            IconButton(onClick = { onIntent(EditorIntent.DuplicateLayer(layer.id)) }, modifier = Modifier.size(30.dp)) {
                MotionIcon(Icons.Rounded.ContentCopy, "Duplicate", tint = TextMid, size = 15)
            }
            IconButton(onClick = { onIntent(EditorIntent.DeleteLayer(layer.id)) }, modifier = Modifier.size(30.dp)) {
                MotionIcon(Icons.Rounded.Delete, "Delete", tint = Amber400, size = 16)
            }
        }
    }
}

@Composable
internal fun EmptyHint(text: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = Ink700, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = TextMid,
            modifier = Modifier.padding(14.dp),
        )
    }
}

internal fun LayerType.icon() = when (this) {
    LayerType.Shape -> Icons.Rounded.Category
    LayerType.Text -> Icons.Rounded.TextFields
    LayerType.Image -> Icons.Rounded.Image
    LayerType.Video -> Icons.Rounded.Videocam
    LayerType.Null -> Icons.Rounded.CropFree
}

internal fun Long.argbColor(): Color = Color((this and 0xFFFFFFFFL).toInt())

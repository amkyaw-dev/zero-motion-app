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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.core.model.Layer
import com.motion.core.model.MaskMode
import com.motion.feature.editor.EditorIntent
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.MotionSlider
import com.motion.ui.components.Variant
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import kotlin.math.roundToInt

/** Vector masks attached to the selected layer. */
@Composable
fun MaskEditor(
    layer: Layer?,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (layer == null) {
        EmptyHint("Select a layer to mask it.")
        return
    }

    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "MASKS (${layer.masks.size})",
                style = MaterialTheme.typography.labelSmall,
                color = TextMid,
                modifier = Modifier.weight(1f),
            )
            MotionButton(
                text = "Add mask",
                variant = Variant.Secondary,
                onClick = { onIntent(EditorIntent.AddMask(layer.id)) },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        if (layer.masks.isEmpty()) {
            EmptyHint("No masks. A mask starts as a rectangle you can feather or invert.")
        }

        layer.masks.forEach { mask ->
            Surface(shape = RoundedCornerShape(10.dp), color = Ink700, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = mask.name.ifBlank { "Mask" },
                            style = MaterialTheme.typography.labelLarge,
                            color = TextHigh,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${mask.points.size} pts",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMid,
                        )
                        IconButton(
                            onClick = { onIntent(EditorIntent.RemoveMask(layer.id, mask.id)) },
                            modifier = Modifier.size(30.dp),
                        ) {
                            MotionIcon(Icons.Rounded.Delete, "Remove mask", tint = TextMid, size = 15)
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MaskMode.entries.toList()) { mode ->
                            FilterChip(
                                selected = mask.mode == mode,
                                onClick = { onIntent(EditorIntent.RemoveMask(layer.id, mask.id)) },
                                label = { Text(mode.name) },
                                enabled = false,
                            )
                        }
                    }

                    MotionSlider(
                        label = "Feather",
                        value = mask.feather,
                        onValueChange = { onIntent(EditorIntent.SetMaskFeather(layer.id, mask.id, it)) },
                        valueRange = 0f..80f,
                        format = { "${it.roundToInt()} px" },
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Invert",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextHigh,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = mask.inverted,
                            onCheckedChange = { onIntent(EditorIntent.SetMaskInverted(layer.id, mask.id, it)) },
                        )
                    }
                }
            }
        }
    }
}

package com.motion.feature.editor.components

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.core.model.EffectType
import com.motion.core.model.Layer
import com.motion.feature.editor.EditorIntent
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.MotionSlider
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400

/** Effect catalog plus the stack applied to the selected layer. */
@Composable
fun EffectBrowser(
    layer: Layer?,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (layer == null) {
        EmptyHint("Select a layer to add effects.")
        return
    }

    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("ADD EFFECT", style = MaterialTheme.typography.labelSmall, color = TextMid)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(EffectType.entries.toList()) { type ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Ink700,
                    modifier = Modifier.padding(vertical = 2.dp),
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        MotionIcon(Icons.Rounded.Add, null, tint = Violet400, size = 14)
                        Text(
                            text = type.label(),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextHigh,
                            modifier = Modifier.clickableEffect { onIntent(EditorIntent.AddEffect(layer.id, type)) },
                        )
                    }
                }
            }
        }

        Text("APPLIED (${layer.effects.size})", style = MaterialTheme.typography.labelSmall, color = TextMid)
        if (layer.effects.isEmpty()) {
            EmptyHint("No effects yet. Tap one above to apply it at full strength.")
        }
        layer.effects.forEach { effect ->
            Surface(shape = RoundedCornerShape(10.dp), color = Ink700, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = effect.name.ifBlank { effect.type.label() },
                            style = MaterialTheme.typography.labelLarge,
                            color = TextHigh,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = effect.enabled,
                            onCheckedChange = { onIntent(EditorIntent.ToggleEffect(layer.id, effect.id)) },
                        )
                        IconButton(
                            onClick = { onIntent(EditorIntent.RemoveEffect(layer.id, effect.id)) },
                            modifier = Modifier.size(30.dp),
                        ) {
                            MotionIcon(Icons.Rounded.Delete, "Remove effect", tint = TextMid, size = 15)
                        }
                    }
                    MotionSlider(
                        label = "Intensity",
                        value = effect.intensity,
                        onValueChange = { onIntent(EditorIntent.SetEffectIntensity(layer.id, effect.id, it)) },
                        valueRange = 0f..2f,
                        format = { "%.2f".format(it) },
                    )
                }
            }
        }
    }
}

private fun EffectType.label(): String = name.replace(Regex("([a-z])([A-Z])"), "$1 $2")

private fun Modifier.clickableEffect(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))

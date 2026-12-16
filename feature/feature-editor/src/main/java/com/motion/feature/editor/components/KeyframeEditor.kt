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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.core.model.Easing
import com.motion.core.model.Layer
import com.motion.feature.editor.AnimatableProperty
import com.motion.feature.editor.EditorIntent
import com.motion.feature.editor.formatTimecode
import com.motion.feature.editor.propertyOf
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.Variant
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import kotlin.math.roundToInt

private val Easings = listOf(Easing.Linear, Easing.EaseIn, Easing.EaseOut, Easing.EaseInOut)

/** Keyframe list for the selected transform channel, with per-key easing. */
@Composable
fun KeyframeEditor(
    layer: Layer?,
    playheadMs: Long,
    selectedProperty: AnimatableProperty,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (layer == null) {
        EmptyHint("Select a layer to animate it.")
        return
    }

    val property = layer.propertyOf(selectedProperty)
    val current = property.valueAt(playheadMs)

    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(AnimatableProperty.entries.toList()) { channel ->
                FilterChip(
                    selected = channel == selectedProperty,
                    onClick = { onIntent(EditorIntent.SelectProperty(channel)) },
                    label = { Text(channel.label) },
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${selectedProperty.label}: ${current.roundToInt()}",
                style = MaterialTheme.typography.labelLarge,
                color = if (property.isAnimated) Cyan400 else TextHigh,
                modifier = Modifier.weight(1f),
            )
            MotionButton(
                text = "Add key",
                variant = Variant.Secondary,
                onClick = {
                    onIntent(EditorIntent.SetKeyframe(layer.id, selectedProperty, playheadMs, current))
                },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            )
            if (property.isAnimated) {
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelMedium,
                    color = Violet400,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .then(Modifier)
                        .clickableText { onIntent(EditorIntent.ClearKeyframes(layer.id, selectedProperty)) },
                )
            }
        }

        if (property.keyframes.isEmpty()) {
            EmptyHint("No keyframes on ${selectedProperty.label}. Move the playhead and press \"Add key\".")
        } else {
            property.keyframes.sortedBy { it.timeMs }.forEachIndexed { index, keyframe ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Ink700,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = formatTimecode(keyframe.timeMs),
                                style = MaterialTheme.typography.labelLarge,
                                color = TextHigh,
                            )
                            Text(
                                text = "value ${keyframe.value.roundToInt()} · ${easingLabel(keyframe.easing)}" +
                                    if (keyframe.hold) " · hold" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMid,
                            )
                        }
                        Text(
                            text = "ease",
                            style = MaterialTheme.typography.labelSmall,
                            color = Violet400,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickableText {
                                    val next = Easings[(Easings.indexOf(keyframe.easing) + 1).mod(Easings.size)]
                                    onIntent(EditorIntent.SetKeyframeEasing(layer.id, selectedProperty, index, next))
                                },
                        )
                        IconButton(
                            onClick = { onIntent(EditorIntent.RemoveKeyframe(layer.id, selectedProperty, index)) },
                            modifier = Modifier.size(30.dp),
                        ) {
                            MotionIcon(Icons.Rounded.Delete, "Remove keyframe", tint = TextMid, size = 15)
                        }
                    }
                }
            }
        }
    }
}

private fun easingLabel(easing: Easing): String = when {
    easing == Easing.Linear -> "linear"
    easing == Easing.EaseIn -> "ease-in"
    easing == Easing.EaseOut -> "ease-out"
    easing == Easing.EaseInOut -> "ease-in-out"
    else -> "bezier(${easing.x1}, ${easing.y1}, ${easing.x2}, ${easing.y2})"
}

private fun Modifier.clickableText(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))

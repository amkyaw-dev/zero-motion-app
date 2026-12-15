package com.motion.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import com.motion.ui.theme.Violet500
import kotlin.math.roundToInt

/**
 * Labelled value slider with a fixed-width readout on the right, matching the
 * editor's transform/motion panels.
 */
@Composable
fun MotionSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    steps: Int = 0,
    format: (Float) -> String = { it.roundToInt().toString() },
    showValue: Boolean = true,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextMid,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium,
            )
            if (showValue) {
                Text(
                    text = format(value),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = Cyan400,
                activeTrackColor = Violet500,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                activeTickColor = Violet400,
                inactiveTickColor = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}

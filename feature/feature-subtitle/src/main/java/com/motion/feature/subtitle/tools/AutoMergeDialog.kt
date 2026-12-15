package com.motion.feature.subtitle.tools

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionSlider
import com.motion.ui.components.Variant

/**
 * Combines short, adjacent cues into one readable block.
 */
@Composable
fun AutoMergeDialog(
    onApply: (Long, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var maxDuration by remember { mutableStateOf(2000f) }
    var maxChars by remember { mutableStateOf(84f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Auto-merge short cues") },
        text = {
            Column {
                Text(
                    text = "Adjacent cues shorter than the maximum duration are merged while the combined text stays readable.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                MotionSlider(
                    label = "Max merged duration",
                    value = maxDuration,
                    onValueChange = { maxDuration = it },
                    valueRange = 500f..6000f,
                    format = { "${it.roundToInt()} ms" },
                )
                MotionSlider(
                    label = "Max combined chars",
                    value = maxChars,
                    onValueChange = { maxChars = it },
                    valueRange = 24f..140f,
                    format = { it.roundToInt().toString() },
                )
            }
        },
        confirmButton = { },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                MotionButton(
                    text = "Merge",
                    variant = Variant.Primary,
                    onClick = {
                        onApply(maxDuration.roundToLong(), maxChars.roundToInt())
                        onDismiss()
                    },
                )
            }
        },
    )
}

private fun Float.roundToInt(): Int = kotlin.math.roundToInt(this)
private fun Float.roundToLong(): Long = java.lang.Math.round(this)
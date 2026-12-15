import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionSlider
import com.motion.ui.components.Variant
package com.motion.feature.subtitle.tools


/**
 * Global time-shift: an offset (ms) applied to every cue — positive delays,
 * negative pulls cues earlier (clamped at zero).
 */
@Composable
fun TimeShiftDialog(
    onApply: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var offsetMs by remember { mutableStateOf(0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Shift all cues") },
        text = {
            Column {
                Text(
                    text = "Use the slider or type the exact offset. Negative values move cues earlier.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                MotionSlider(
                    label = "Offset",
                    value = offsetMs,
                    onValueChange = { offsetMs = it },
                    valueRange = -10_000f..10_000f,
                    format = { "${it.roundToInt()} ms" },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = offsetMs.roundToInt().toString(),
                        onValueChange = { value ->
                            offsetMs = value.toFloatOrNull() ?: 0f
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("ms") },
                        singleLine = true,
                    )
                }
            }
        },
        confirmButton = { },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                MotionButton(
                    text = "Apply",
                    variant = Variant.Primary,
                    onClick = { onApply(offsetMs.roundToLong()); onDismiss() },
                )
            }
        },
    )
}

private fun Float.roundToInt(): Int = kotlin.math.roundToInt(this)
private fun Float.roundToLong(): Long = java.lang.Math.round(this)
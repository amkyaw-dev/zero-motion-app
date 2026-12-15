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
 * Splits cues whose text exceeds [maxCharsPerCue] into smaller, better-paced
 * cues.
 */
@Composable
fun AutoSplitDialog(
    onApply: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var maxChars by remember { mutableStateOf(42f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Auto-split long cues") },
        text = {
            Column {
                Text(
                    text = "Cues longer than the threshold are split at line or word boundaries; time is shared across the parts.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(14.dp))
                MotionSlider(
                    label = "Max chars / cue",
                    value = maxChars,
                    onValueChange = { maxChars = it },
                    valueRange = 12f..80f,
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
                    text = "Split",
                    variant = Variant.Primary,
                    onClick = { onApply(maxChars.roundToInt()); onDismiss() },
                )
            }
        },
    )
}

private fun Float.roundToInt(): Int = kotlin.math.roundToInt(this)
package com.motion.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Debounced-free numeric wheel for entering subtitle/export time codes
 * (`HH:MM:SS,mmm`). Each unit is a [WheelPicker]; all four stay in sync so
 * combined values never overflow across columns.
 */
@Composable
fun TimecodePicker(
    valueMs: Long,
    onValueChanged: (Long) -> Unit,
    modifier: Modifier = Modifier,
    showMilliseconds: Boolean = true,
) {
    val safeValue = valueMs.coerceAtLeast(0)
    val hours = ((safeValue / 3_600_000L) % 100).toInt()
    val minutes = ((safeValue / 60_000L) % 60).toInt()
    val seconds = ((safeValue / 1000L) % 60).toInt()
    val millis = (safeValue % 1000L).toInt()

    fun compose(h: Int, m: Int, s: Int, ms: Int): Long =
        h.toLong() * 3_600_000L + m.toLong() * 60_000L + s.toLong() * 1000L + ms

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        WheelUnitColumn(
            label = "HOURS",
            value = hours,
            range = 0..99,
            format = { it.toString().padStart(2, '0') },
            onChanged = { onValueChanged(compose(it, minutes, seconds, millis)) },
        )
        Separator(":")
        WheelUnitColumn(
            label = "MIN",
            value = minutes,
            range = 0..59,
            format = { it.toString().padStart(2, '0') },
            onChanged = { onValueChanged(compose(hours, it, seconds, millis)) },
        )
        Separator(":")
        WheelUnitColumn(
            label = "SEC",
            value = seconds,
            range = 0..59,
            format = { it.toString().padStart(2, '0') },
            onChanged = { onValueChanged(compose(hours, minutes, it, millis)) },
        )
        if (showMilliseconds) {
            Separator(",")
            WheelUnitColumn(
                label = "MS",
                value = millis,
                range = 0..999,
                format = { it.toString().padStart(3, '0') },
                onChanged = { onValueChanged(compose(hours, minutes, seconds, it)) },
            )
        }
    }
}

@Composable
private fun WheelUnitColumn(
    label: String,
    value: Int,
    range: IntRange,
    onChanged: (Int) -> Unit,
    format: (Int) -> String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        WheelPicker(
            value = value,
            range = range,
            onValueChanged = onChanged,
            modifier = Modifier.width(64.dp),
            format = format,
            visibleItems = 3,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun Separator(ch: String) {
    Text(
        text = ch,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
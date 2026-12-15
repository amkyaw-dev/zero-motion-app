package com.motion.feature.subtitle.editing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.Variant
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh

/**
 * Fine-grained timing tweaks: ±10ms / ±100ms nudges (mirrors media keyboards),
 * an add-cue-at-playhead button and a live playhead readout.
 */
@Composable
fun NudgeButtons(
    onNudge: (Long) -> Unit,
    onAdd: () -> Unit,
    playheadMs: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        NudgeChip("−100") { onNudge(-100L) }
        NudgeChip("−10") { onNudge(-10L) }
        NudgeChip("+10") { onNudge(10L) }
        NudgeChip("+100") { onNudge(100L) }

        Box(Modifier.weight(1f))

        MotionButton(
            text = "Add cue",
            variant = Variant.Secondary,
            onClick = onAdd,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun NudgeChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        color = Ink700,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
            ),
            color = TextHigh,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

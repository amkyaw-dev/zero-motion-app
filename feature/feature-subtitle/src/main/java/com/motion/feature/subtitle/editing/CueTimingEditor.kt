package com.motion.feature.subtitle.editing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.TimecodePicker
import com.motion.ui.components.Variant
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextMid

/**
 * Two timecode wheels (start → end) with quick actions that snap the start or
 * end to the current preview playhead.
 */
@Composable
fun CueTimingEditor(
    startMs: Long,
    endMs: Long,
    playheadMs: Long,
    onTimingChange: (Long, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "TIMING",
            style = MaterialTheme.typography.labelSmall,
            color = TextMid,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Ink700)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Start", style = MaterialTheme.typography.labelSmall, color = TextMid)
                TimecodePicker(
                    valueMs = startMs,
                    onValueChanged = { newStart -> onTimingChange(newStart, endMs.coerceAtLeast(newStart)) },
                    showMilliseconds = true,
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("End", style = MaterialTheme.typography.labelSmall, color = TextMid)
                TimecodePicker(
                    valueMs = endMs,
                    onValueChanged = { newEnd -> onTimingChange(startMs.coerceAtMost(newEnd), newEnd) },
                    showMilliseconds = true,
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                MotionButton(
                    text = "Start @ now",
                    variant = Variant.Secondary,
                    onClick = { onTimingChange(playheadMs, endMs.coerceAtLeast(playheadMs)) },
                )
                MotionButton(
                    text = "End @ now",
                    variant = Variant.Secondary,
                    onClick = { onTimingChange(startMs.coerceAtMost(playheadMs), playheadMs) },
                )
            }
        }
    }
}

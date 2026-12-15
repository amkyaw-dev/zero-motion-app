package com.motion.feature.subtitle.tools

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.MotionSlider
import com.motion.ui.components.Variant
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid

/**
 * Audio-marker sync. Tap *capture* while the preview plays to record a marker,
 * then align the first cue with that marker. Wires into
 * [com.motion.core.subtitle.operations.SyncOperation] in the live implementation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncToolPanel(
    playheadMs: Long,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = androidx.compose.ui.graphics.Color(0xFF13141C)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Sync to audio marker", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Play the clip and tap capture at the spoken word. Cues are then aligned so the first cue lands on the marker.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMid,
            )
            Spacer(Modifier.height(16.dp))

            androidx.compose.material3.Surface(
                onClick = {},
                shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                color = Cyan400,
            ) {
                Row(
                    Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MotionIcon(imageVector = Icons.Rounded.Mic, contentDescription = null, tint = Color.Black, size = 20)
                    Spacer(Modifier.height(0.dp))
                    Text(
                        text = "Capture @ ${ms(playheadMs)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Black,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            MotionSlider(
                label = "Marker offset",
                value = 0f,
                onValueChange = {},
                valueRange = -2000f..2000f,
                showValue = false,
            )

            Spacer(Modifier.height(10.dp))

            MotionButton(
                text = "Align cues",
                variant = Variant.Primary,
                onClick = { onDismiss() },
            )
        }
    }
}

private fun ms(ms: Long): String = com.motion.core.subtitle.timecode.TimecodeFormatter.format(
    ms,
    com.motion.core.subtitle.timecode.TimecodeFormatter.Format.SRT,
)

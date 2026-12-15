package com.motion.feature.subtitle.list

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motion.core.model.SubtitleCue
import com.motion.core.subtitle.timecode.TimecodeFormatter
import com.motion.ui.components.MotionIcon
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import com.motion.ui.theme.Violet500

/**
 * A single row in the cue list: index pill, timing, text preview, quick
 * duplicate/delete actions. Highlighted when selected.
 */
@Composable
fun CueListItem(
    cue: SubtitleCue,
    index: Int,
    selected: Boolean,
    onClick: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) Violet500.copy(alpha = 0.16f) else Ink800,
        label = "cueBg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Index pill.
        Box(
            Modifier
                .width(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) Violet500 else Ink700)
                .padding(vertical = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = (index + 1).toString(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else TextMid,
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f)) {
            Text(
                text = timecode(cue.startMs) + " → " + timecode(cue.endMs),
                style = MaterialTheme.typography.labelSmall,
                color = Violet400,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = cue.lines.joinToString(" / ").ifEmpty { "<empty>" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (cue.lines.joinToString().isBlank()) TextMid else TextHigh,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        RowAction(Icons.Rounded.ContentCopy, "Duplicate", onDuplicate)
        Spacer(Modifier.width(4.dp))
        RowAction(Icons.Rounded.Close, "Delete", onDelete)
    }
}

@Composable
private fun RowAction(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = Ink700,
    ) {
        MotionIcon(
            imageVector = icon,
            contentDescription = description,
            tint = TextMid,
            size = 16,
            modifier = Modifier.padding(6.dp),
        )
    }
}

private fun timecode(ms: Long): String = TimecodeFormatter.format(ms, TimecodeFormatter.Format.SRT)

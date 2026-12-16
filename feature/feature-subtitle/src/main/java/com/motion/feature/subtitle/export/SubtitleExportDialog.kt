package com.motion.feature.subtitle.export

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.motion.core.model.SubtitleFormat
import com.motion.feature.subtitle.SubtitleEditorState
import com.motion.ui.components.MotionButton
import com.motion.ui.components.Variant
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400

/**
 * Export sheet: choose a sidecar format and review the serialized preview. A
 * burn-in toggle routes to [BurnInOptionsSheet] (video compositing path).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleExportDialog(
    state: SubtitleEditorState,
    onDismiss: () -> Unit,
    onExport: (SubtitleFormat) -> Unit,
) {
    var selectedFormat by remember { mutableStateOf(state.track.format) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = androidx.compose.ui.graphics.Color(0xFF13141C)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
        ) {
            Text("Export subtitles", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Sidecar files keep captions in a separate .srt/.vtt that any player can load.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMid,
            )
            Spacer(Modifier.height(14.dp))

            Row {
                SubtitleFormat.entries.forEach { format ->
                    val active = format == selectedFormat
                    val supported = format != SubtitleFormat.ASS
                    androidx.compose.material3.Surface(
                        onClick = { if (supported) selectedFormat = format },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) Violet400.copy(alpha = 0.2f) else Ink800,
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
                        Text(
                            text = format.extension.uppercase() + if (supported) "" else " (soon)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) TextHigh else TextMid,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text("Preview", style = MaterialTheme.typography.labelSmall, color = TextMid)
            Spacer(Modifier.height(6.dp))
            PreviewPanel(state.track, selectedFormat)

            Spacer(Modifier.height(16.dp))
            MotionButton(
                text = "Export .${selectedFormat.extension}",
                variant = Variant.Primary,
                onClick = { onExport(selectedFormat) },
            )
        }
    }
}

@Composable
private fun PreviewPanel(track: com.motion.core.model.SubtitleTrack, format: SubtitleFormat) {
    val serializer = when (format) {
        SubtitleFormat.SRT -> com.motion.core.subtitle.serializer.SubtitleSerializer.SRT
        SubtitleFormat.VTT -> com.motion.core.subtitle.serializer.SubtitleSerializer.VTT
        SubtitleFormat.ASS -> null
    }
    val preview = serializer?.serialize(track)?.lines()?.take(10)?.joinToString("\n") ?: "ASS export not available yet"
    Text(
        text = preview,
        style = MaterialTheme.typography.bodySmall,
        color = TextMid,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Ink800)
            .padding(12.dp),
    )
}

package com.motion.feature.subtitle.upload

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.motion.feature.subtitle.SubtitleEditorState
import com.motion.ui.components.MotionIcon
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400

/**
 * Import entry point: pick an .srt/.vtt/.ass file (SAF), or load the built-in
 * sample track. Shows upload progress while the file streams in.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleUploadSheet(
    state: SubtitleEditorState,
    onDismiss: () -> Unit,
    onLoadSample: () -> Unit,
    onPickFile: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = androidx.compose.ui.graphics.Color(0xFF13141C)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
        ) {
            Text("Import subtitles", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "SRT, VTT and ASS/SSA files are parsed with encoding detection and then validated before they land on the timeline.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMid,
            )
            Spacer(Modifier.height(16.dp))

            UploadOption(
                icon = Icons.Rounded.Description,
                title = "Choose file",
                subtitle = "Browse your device",
                onClick = onPickFile,
            )
            Spacer(Modifier.height(8.dp))
            UploadOption(
                icon = Icons.Rounded.Science,
                title = "Load sample",
                subtitle = "Try with built-in SRT",
                onClick = onLoadSample,
            )

            if (state.upload.isUploading) {
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { state.upload.progress },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Reading ${state.upload.fileName ?: "file"}…",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMid,
                )
            }
        }
    }
}

@Composable
private fun UploadOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Ink800,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MotionIcon(imageVector = icon, contentDescription = null, tint = Violet400, size = 24)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextHigh)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMid)
            }
        }
    }
}

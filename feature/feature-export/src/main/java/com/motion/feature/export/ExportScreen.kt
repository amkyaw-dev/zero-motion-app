package com.motion.feature.export

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.motion.core.export.ExportConfig
import com.motion.feature.export.molecules.ExportOptionsPanel
import com.motion.feature.export.molecules.ExportProgress
import com.motion.feature.export.molecules.ExportResultSheet
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.Variant
import com.motion.ui.theme.Black900
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.Ink850
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Warning

@Composable
fun ExportScreen(
    state: ExportViewModel.UiState,
    onBack: () -> Unit,
    onConfigChange: ((ExportConfig) -> ExportConfig) -> Unit,
    onStartExport: () -> Unit = {},
    onDismissMessage: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black900)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Ink850)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp),
                color = Ink700,
            ) {
                MotionIcon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextHigh,
                    size = 22,
                    modifier = Modifier.padding(8.dp),
                )
            }
            Spacer(Modifier.padding(start = 10.dp))
            Column {
                Text("Export", style = MaterialTheme.typography.titleLarge, color = TextHigh)
                Text(
                    text = state.projectName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMid,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Summary card.
        Column(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Ink800)
                .padding(14.dp),
        ) {
            Text("Composition", style = MaterialTheme.typography.labelSmall, color = Cyan400)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${state.config.width}×${state.config.height} · ${state.config.fps.toInt()} fps",
                style = MaterialTheme.typography.titleMedium,
                color = TextHigh,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${state.cueCount} subtitle cue(s) · ${state.issueCount} validation issue(s)",
                style = MaterialTheme.typography.labelSmall,
                color = if (state.issueCount > 0) Warning else TextMid,
            )
        }

        Spacer(Modifier.height(18.dp))
        ExportOptionsPanel(
            config = state.config,
            onResolution = { w, h -> onConfigChange { it.copy(width = w, height = h) } },
            onFps = { fps -> onConfigChange { it.copy(fps = fps) } },
            onBurnIn = { enabled -> onConfigChange { it.copy(burnInSubtitles = enabled) } },
            onSubtitleFormat = { format -> onConfigChange { it.copy(subtitleFormat = format) } },
        )

        Spacer(Modifier.height(20.dp))
        if (state.isExporting) {
            ExportProgress(progress = state.progress, label = "Encoding video…")
        } else {
            MotionButton(
                text = if (state.config.burnInSubtitles) "Render with burned-in subtitles" else "Export MP4",
                variant = Variant.Primary,
                onClick = onStartExport,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        Spacer(Modifier.height(28.dp))
    }

    state.message?.let { message ->
        ExportResultSheet(message = message, onDismiss = onDismissMessage)
    }
}

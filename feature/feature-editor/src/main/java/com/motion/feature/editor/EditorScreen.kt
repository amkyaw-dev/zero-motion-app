package com.motion.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
import com.motion.ui.theme.Violet400

@Composable
fun EditorScreen(
    state: EditorViewModel.UiState,
    onBack: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenExport: () -> Unit,
) {
    val project = state.project
    val composition = project?.activeComposition

    Column(
        Modifier
            .fillMaxSize()
            .background(Black900)
            .navigationBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Ink850)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(onClick = onBack, shape = RoundedCornerShape(10.dp), color = Ink700) {
                MotionIcon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextHigh,
                    size = 22,
                    modifier = Modifier.padding(8.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = project?.name ?: if (state.loading) "Loading…" else "Untitled",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextHigh,
                )
                Text(
                    text = composition?.let { "${it.width}×${it.height} · ${it.layers.size} layer(s)" }
                        ?: "No composition",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMid,
                )
            }
        }

        // Preview stage.
        Box(
            Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Ink800, Color(0xFF1B1E2E), Black900))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Preview",
                style = MaterialTheme.typography.labelMedium,
                color = TextMid,
            )
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x99000000))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "00:00:00,000",
                    style = MaterialTheme.typography.labelSmall,
                    color = Cyan400,
                )
            }
        }

        // Timeline summary lane.
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
        ) {
            Text("TIMELINE", style = MaterialTheme.typography.labelSmall, color = Violet400)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Ink800)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val cues = composition?.subtitleTrack?.cues?.size ?: 0
                Text(
                    text = "${composition?.layers?.size ?: 0} layers",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextHigh,
                )
                Text("·", style = MaterialTheme.typography.labelMedium, color = TextMid)
                Text(
                    text = "$cues subtitle cue(s)",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (cues > 0) Cyan400 else TextMid,
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MotionButton(
                text = "Subtitles",
                variant = Variant.Secondary,
                icon = {
                    MotionIcon(
                        imageVector = Icons.Rounded.Subtitles,
                        contentDescription = null,
                        tint = Violet400,
                        size = 18,
                    )
                },
                onClick = onOpenSubtitles,
                modifier = Modifier.weight(1f),
            )
            MotionButton(
                text = "Export",
                variant = Variant.Primary,
                icon = {
                    MotionIcon(
                        imageVector = Icons.Rounded.IosShare,
                        contentDescription = null,
                        tint = Color.White,
                        size = 18,
                    )
                },
                onClick = onOpenExport,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

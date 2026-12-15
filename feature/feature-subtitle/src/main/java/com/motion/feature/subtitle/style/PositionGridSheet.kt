package com.motion.feature.subtitle.style

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.motion.core.model.SubtitleAnchor
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet500

/**
 * Nine-point anchor grid. Tapping a cell sets where the cue box is pinned on
 * the screen (bottom-center is the classic default).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PositionGridSheet(
    selected: SubtitleAnchor,
    onSelect: (SubtitleAnchor) -> Unit,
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
            Text("Anchor position", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Where on screen the cue is pinned",
                style = MaterialTheme.typography.bodySmall,
                color = TextMid,
            )
            Spacer(Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                repeat(3) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) { col ->
                            val anchor = anchorAt(col, row)
                            val active = anchor == selected
                            Box(
                                Modifier
                                    .size(72.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                    .background(if (active) Violet500.copy(alpha = 0.25f) else Ink800)
                                    .border(1.dp, if (active) Cyan400 else Ink700, androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                    .clickable { onSelect(anchor) },
                                contentAlignment = anchorContentAlignment(anchor),
                            ) {
                                Box(
                                    Modifier
                                        .size(if (active) 12.dp else 8.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(if (active) Cyan400 else TextMid),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun anchorAt(col: Int, row: Int): SubtitleAnchor = when {
    col == 0 && row == 0 -> SubtitleAnchor.TopLeft
    col == 1 && row == 0 -> SubtitleAnchor.TopCenter
    col == 2 && row == 0 -> SubtitleAnchor.TopRight
    col == 0 && row == 1 -> SubtitleAnchor.MiddleLeft
    col == 1 && row == 1 -> SubtitleAnchor.MiddleCenter
    col == 2 && row == 1 -> SubtitleAnchor.MiddleRight
    col == 0 && row == 2 -> SubtitleAnchor.BottomLeft
    col == 1 && row == 2 -> SubtitleAnchor.BottomCenter
    else -> SubtitleAnchor.BottomRight
}

private fun anchorContentAlignment(anchor: SubtitleAnchor): Alignment = when (anchor) {
    SubtitleAnchor.TopLeft -> Alignment.TopStart
    SubtitleAnchor.TopCenter -> Alignment.TopCenter
    SubtitleAnchor.TopRight -> Alignment.TopEnd
    SubtitleAnchor.MiddleLeft -> Alignment.CenterStart
    SubtitleAnchor.MiddleCenter -> Alignment.Center
    SubtitleAnchor.MiddleRight -> Alignment.CenterEnd
    SubtitleAnchor.BottomLeft -> Alignment.BottomStart
    SubtitleAnchor.BottomCenter -> Alignment.BottomCenter
    SubtitleAnchor.BottomRight -> Alignment.BottomEnd
}

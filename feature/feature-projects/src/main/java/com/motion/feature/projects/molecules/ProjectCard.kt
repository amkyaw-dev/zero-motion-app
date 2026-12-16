package com.motion.feature.projects.molecules

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motion.core.model.Project
import com.motion.ui.components.MotionIcon
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import com.motion.ui.theme.Violet500

/** Card representing a saved project in the projects grid. */
@Composable
fun ProjectCard(
    project: Project,
    onClick: () -> Unit,
    onOpenSubtitles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, com.motion.ui.theme.Hairline),
        color = com.motion.ui.theme.SurfaceCard,
    ) {
        Column(Modifier.padding(12.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(Violet500.copy(alpha = 0.55f), Ink700, Cyan400.copy(alpha = 0.25f))),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "16:9",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = project.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextHigh,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${project.compositions.size} comp · ${project.activeComposition?.subtitleTrack?.cues?.size ?: 0} cues",
                style = MaterialTheme.typography.labelSmall,
                color = TextMid,
                maxLines = 1,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onOpenSubtitles,
                    shape = RoundedCornerShape(8.dp),
                    color = Violet500.copy(alpha = 0.18f),
                ) {
                    Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MotionIcon(
                            imageVector = Icons.Rounded.Subtitles,
                            contentDescription = null,
                            tint = Violet400,
                            size = 14,
                        )
                        Text(
                            text = "Subtitles",
                            style = MaterialTheme.typography.labelSmall,
                            color = Violet400,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
        }
    }
}
package com.motion.feature.subtitle.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.core.subtitle.validation.ValidationIssue
import com.motion.ui.theme.Danger
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Warning

/**
 * Lists static-analysis issues found by [com.motion.core.subtitle.validation.SubtitleValidator]:
 * overlaps, gaps, empty text, too-short cues and out-of-bounds timing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidationPanel(
    issues: List<ValidationIssue>,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = androidx.compose.ui.graphics.Color(0xFF13141C)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
        ) {
            val errors = issues.count { it.severity == ValidationIssue.Severity.Error }
            Text(
                text = "Validation · $errors issues",
                style = MaterialTheme.typography.titleLarge,
                color = TextHigh,
            )
            Spacer(Modifier.height(10.dp))

            if (issues.isEmpty()) {
                Text(
                    text = "All clear — no issues found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = com.motion.ui.theme.Success,
                )
                Spacer(Modifier.height(10.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(issues, key = { it.code.name + it.startMs }) { issue ->
                        IssueRow(issue)
                    }
                }
            }
        }
    }
}

@Composable
private fun IssueRow(issue: ValidationIssue) {
    val color = when (issue.severity) {
        ValidationIssue.Severity.Error -> Danger
        ValidationIssue.Severity.Warning -> Warning
        ValidationIssue.Severity.Info -> TextMid
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Ink800)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(color.copy(alpha = 0.2f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = issue.severity.name,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = issue.message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextHigh,
            )
            if (issue.cueIds.isNotEmpty()) {
                Text(
                    text = "cue ${issue.cueIds.first().takeLast(4)} · ${ms(issue.startMs)}–${ms(issue.endMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMid,
                )
            }
        }
    }
}

private fun ms(time: Long?): String = time?.toString() ?: "—"
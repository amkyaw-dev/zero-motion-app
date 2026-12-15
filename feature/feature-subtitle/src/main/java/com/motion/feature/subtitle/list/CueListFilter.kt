package com.motion.feature.subtitle.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextMid

/** Which cues [CueListPanel] shows. */
enum class CueListFilter(val label: String) {
    All("All"),
    AroundPlayhead("Near playhead"),
    Issues("Issues only"),
}

/**
 * A compact segmented control for slice-views of the cue list.
 */
@Composable
fun CueListFilterBar(
    selected: CueListFilter,
    onSelected: (CueListFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CueListFilter.entries.forEach { filter ->
            val active = filter == selected
            Surface(
                onClick = { onSelected(filter) },
                shape = RoundedCornerShape(8.dp),
                color = if (active) MaterialTheme.colorScheme.primary else Ink700,
            ) {
                Text(
                    text = filter.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Color.White else TextMid,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
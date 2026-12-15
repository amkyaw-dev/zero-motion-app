package com.motion.feature.subtitle.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.motion.core.model.SubtitleCue
import com.motion.ui.components.MotionButton
import com.motion.ui.components.Variant
import com.motion.ui.theme.Black900
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid

/**
 * Scrollable list of cues with a playhead "now" bar and an empty state.
 * Supports filtering via [CueListFilterBar].
 */
@Composable
fun CueListPanel(
    cues: List<SubtitleCue>,
    selectedCueId: String?,
    playheadMs: Long,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf(CueListFilter.All) }

    val filtered = remember(cues, filter, playheadMs) {
        when (filter) {
            CueListFilter.All -> cues
            CueListFilter.AroundPlayhead -> cues.filter {
                it.startMs <= playheadMs + 3000L && it.endMs >= playheadMs - 3000L
            }
            CueListFilter.Issues -> cues // issues are surfaced by the validator panel
        }
    }

    Column(modifier = modifier.fillMaxSize().background(Black900)) {
        CueListFilterBar(selected = filter, onSelected = { filter = it })

        if (cues.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No cues yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextHigh,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Import an .srt/.vtt/.ass file, load the sample, or add your first cue.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMid,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    MotionButton(
                        text = "Add first cue",
                        variant = Variant.Primary,
                        onClick = onAdd,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item {
                    NowPlayingBar(playheadMs, Modifier.padding(horizontal = 2.dp, vertical = 4.dp))
                }
                itemsIndexed(filtered, key = { _, cue -> cue.id }) { index, cue ->
                    CueListItem(
                        cue = cue,
                        index = index,
                        selected = cue.id == selectedCueId,
                        onClick = { onSelect(cue.id) },
                        onDuplicate = { onDuplicate(cue.id) },
                        onDelete = { onDelete(cue.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NowPlayingBar(playheadMs: Long, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .height(2.dp)
                .padding(end = 40.dp),
        )
        Text(
            text = "▶ ${com.motion.core.subtitle.timecode.TimecodeFormatter.format(playheadMs, com.motion.core.subtitle.timecode.TimecodeFormatter.Format.SRT)}",
            style = MaterialTheme.typography.labelSmall,
            color = Cyan400,
        )
    }
}

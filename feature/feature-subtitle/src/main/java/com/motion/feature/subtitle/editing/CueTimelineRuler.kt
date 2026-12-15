package com.motion.feature.subtitle.editing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.motion.core.model.SubtitleCue
import com.motion.core.subtitle.timecode.TimecodeFormatter
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import com.motion.ui.theme.Violet500

private const val RULER_HEIGHT = 44.0

/**
 * Visual cue timeline: a full-width lane of cue blocks over the entire track,
 * each tap seeks and selects, and a cyan playhead rides the current time.
 */
@Composable
fun CueTimelineRuler(
    cues: List<SubtitleCue>,
    trackDurationMs: Long,
    playheadMs: Long,
    selectedCueId: String?,
    onSeek: (Long) -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Tap the timeline to seek · hold to select",
            style = MaterialTheme.typography.labelSmall,
            color = TextMid,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp),
        )

        TimelineCanvas(
            cues = cues,
            trackDurationMs = trackDurationMs,
            playheadMs = playheadMs,
            selectedCueId = selectedCueId,
            onSeek = onSeek,
            onSelect = onSelect,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .padding(top = 22.dp, start = 10.dp, end = 10.dp),
        )

        Text(
            text = timecode(playheadMs),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
            color = Cyan400,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp),
        )
    }
}

@Composable
private fun TimelineCanvas(
    cues: List<SubtitleCue>,
    trackDurationMs: Long,
    playheadMs: Long,
    selectedCueId: String?,
    onSeek: (Long) -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .pointerInput(cues, trackDurationMs) {
                detectTapGestures { position ->
                    val x = position.x
                    val time = (x / size.width).toDouble().coerceIn(0.0, 1.0) * trackDurationMs
                    onSeek(time.toLong())
                    val tapped = cues.firstOrNull {
                        val startFrac = it.startMs.toFloat() / trackDurationMs
                        val endFrac = it.endMs.toFloat() / trackDurationMs
                        x >= startFrac.coerceIn(0f, 1f) * size.width &&
                            x <= endFrac.coerceIn(0f, 1f) * size.width
                    }
                    if (tapped != null) onSelect(tapped.id)
                }
            },
    ) {
        val laneColor = Ink700
        drawRoundRect(
            color = laneColor,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
        )

        // Cue blocks.
        val blockTop = 6f
        val blockHeight = size.height - 12f
        cues.forEach { cue ->
            val startFrac = cue.startMs.toFloat() / trackDurationMs
            val endFrac = cue.endMs.toFloat() / trackDurationMs
            val left = startFrac.coerceIn(0f, 1f) * size.width
            val right = endFrac.coerceIn(0f, 1f) * size.width
            if (right > left) {
                val selected = cue.id == selectedCueId
                drawRoundRect(
                    color = if (selected) Violet500 else Violet400.copy(alpha = 0.55f),
                    topLeft = Offset(left, blockTop),
                    size = androidx.compose.ui.geometry.Size(right - left, blockHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                )
                if (selected) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.7f),
                        topLeft = Offset(left, blockTop),
                        size = androidx.compose.ui.geometry.Size(right - left, blockHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                        style = Stroke(width = 2f),
                    )
                }
            }
        }

        // Playhead.
        val playFrac = (playheadMs.toFloat() / trackDurationMs).coerceIn(0f, 1f)
        val x = playFrac * size.width
        drawCircle(color = Cyan400, radius = 5f, center = Offset(x, size.height / 2f))
        drawLine(
            color = Cyan400,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 2f,
        )

        // Right-edge duration label is rendered by the parent.
    }
}

private fun timecode(ms: Long): String = TimecodeFormatter.format(ms, TimecodeFormatter.Format.SRT)

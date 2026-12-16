package com.motion.feature.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motion.core.model.SubtitleAnchor
import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleStyle

/**
 * Burns the cue that is live at the playhead into the preview, mirroring what
 * the exporter writes: anchor, fill, outline, shadow and background box.
 */
@Composable
fun SubtitleOverlay(
    cue: SubtitleCue?,
    style: SubtitleStyle?,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 15.sp,
) {
    if (cue == null || style == null || cue.lines.isEmpty()) return

    val text = cue.lines.joinToString("\n")
    val fill = style.fillColor.toColor()
    val outline = style.outlineColor.toColor()

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            Modifier
                .align(style.anchor.toAlignment())
                .padding(bottom = style.marginBottomDp().dp, top = 6.dp, start = 12.dp, end = 12.dp)
                .then(
                    if (style.backgroundEnabled) {
                        Modifier.background(style.backgroundColor.toColor(), androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = if (style.backgroundEnabled) 8.dp else 0.dp, vertical = if (style.backgroundEnabled) 3.dp else 0.dp),
        ) {
            if (style.outlineWidth > 0f) {
                Text(
                    text = text,
                    color = outline,
                    fontSize = fontSize,
                    lineHeight = fontSize * style.lineSpacing,
                    fontWeight = FontWeight(style.fontWeight.coerceIn(100, 900)),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(0.7.dp),
                )
            }
            Text(
                text = text,
                color = fill,
                fontSize = fontSize,
                lineHeight = fontSize * style.lineSpacing,
                fontWeight = FontWeight(style.fontWeight.coerceIn(100, 900)),
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun SubtitleAnchor.toAlignment(): Alignment = when (this) {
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

private fun SubtitleStyle.marginBottomDp(): Int =
    (marginBottomPx / 6f).toInt().coerceIn(0, 64)

internal fun Long.toColor(): Color = Color((this and 0xFFFFFFFFL).toInt())

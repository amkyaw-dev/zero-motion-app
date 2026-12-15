package com.motion.feature.export.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.core.export.ExportConfig
import com.motion.core.model.SubtitleFormat
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400

private val Resolutions = listOf(1280 to 720, 1920 to 1080, 3840 to 2160)
private val FrameRates = listOf(24f, 30f, 60f)

@Composable
fun ExportOptionsPanel(
    config: ExportConfig,
    onResolution: (Int, Int) -> Unit,
    onFps: (Float) -> Unit,
    onBurnIn: (Boolean) -> Unit,
    onSubtitleFormat: (SubtitleFormat) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        SectionLabel("RESOLUTION")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Resolutions.forEach { (w, h) ->
                val active = config.width == w && config.height == h
                ChoiceChip(
                    label = if (h >= 2160) "4K" else "${h}p",
                    active = active,
                    onClick = { onResolution(w, h) },
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionLabel("FRAME RATE")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FrameRates.forEach { fps ->
                ChoiceChip(
                    label = "${fps.toInt()} fps",
                    active = config.fps == fps,
                    onClick = { onFps(fps) },
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionLabel("SUBTITLES")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SubtitleFormat.entries.forEach { format ->
                val supported = format != SubtitleFormat.ASS
                ChoiceChip(
                    label = "." + format.extension + if (supported) "" else " soon",
                    active = config.subtitleFormat == format,
                    onClick = { if (supported) onSubtitleFormat(format) },
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Burn subtitles into video", style = MaterialTheme.typography.bodyMedium, color = TextHigh, fontWeight = FontWeight.Medium)
                Text(
                    text = "Draws captions over every frame instead of writing a sidecar file",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMid,
                )
            }
            Switch(checked = config.burnInSubtitles, onCheckedChange = onBurnIn)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = Violet400,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun ChoiceChip(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (active) Violet400.copy(alpha = 0.18f) else Ink700,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) TextHigh else TextMid,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

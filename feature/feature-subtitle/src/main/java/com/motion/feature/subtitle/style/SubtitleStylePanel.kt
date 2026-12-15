package com.motion.feature.subtitle.style

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.core.model.SubtitleStyle
import com.motion.feature.subtitle.SubtitleEditorState
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.MotionSlider
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.Violet400

/**
 * The style drawer. Sliders and toggles live here; sub-sheets (font, color,
 * position) are opened via the quick-links at the top.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleStylePanel(
    state: SubtitleEditorState,
    onDismiss: () -> Unit,
    onFonts: () -> Unit,
    onColors: () -> Unit,
    onPosition: () -> Unit,
    onUpdate: ((SubtitleStyle) -> SubtitleStyle) -> Unit,
) {
    val style = state.style
    var fontSize by remember { mutableFloatStateOf(style.fontSize) }
    var outlineWidth by remember { mutableFloatStateOf(style.outlineWidth) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = androidx.compose.ui.graphics.Color(0xFF13141C),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Subtitle style",
                style = MaterialTheme.typography.titleLarge,
                color = TextHigh,
            )

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyleQuickLink(Icons.Rounded.FontDownload, "Font") { onFonts() }
                StyleQuickLink(Icons.Rounded.FormatColorFill, "Colors") { onColors() }
                StyleQuickLink(Icons.Rounded.GridOn, "Position") { onPosition() }
            }

            Spacer(Modifier.height(18.dp))

            MotionSlider(
                label = "Size",
                value = fontSize,
                onValueChange = {
                    fontSize = it
                    onUpdate { s -> s.copy(fontSize = it) }
                },
                valueRange = 12f..96f,
                format = { "${it.toInt()}px" },
            )

            MotionSlider(
                label = "Outline",
                value = outlineWidth,
                onValueChange = {
                    outlineWidth = it
                    onUpdate { s -> s.copy(outlineWidth = it) }
                },
                valueRange = 0f..12f,
                format = { "${it.toInt()}px" },
            )

            Spacer(Modifier.height(6.dp))

            StyleSwitchRow(
                label = "Bold",
                checked = style.bold,
                onCheckedChange = { onUpdate { s -> s.copy(bold = it) } },
            )
            StyleSwitchRow(
                label = "Italic",
                checked = style.italic,
                onCheckedChange = { onUpdate { s -> s.copy(italic = it) } },
            )
            StyleSwitchRow(
                label = "ALL CAPS",
                checked = style.uppercase,
                onCheckedChange = { onUpdate { s -> s.copy(uppercase = it) } },
            )
            StyleSwitchRow(
                label = "Background box",
                checked = style.backgroundEnabled,
                onCheckedChange = { onUpdate { s -> s.copy(backgroundEnabled = it) } },
            )
            StyleSwitchRow(
                label = "Shadow",
                checked = style.shadowBlur > 0f,
                onCheckedChange = { enabled ->
                    onUpdate { s -> s.copy(shadowBlur = if (enabled) 4f else 0f) }
                },
            )
        }
    }
}

@Composable
private fun StyleQuickLink(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Ink700,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MotionIcon(imageVector = icon, contentDescription = null, tint = Violet400, size = 18)
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextHigh)
        }
    }
}

@Composable
private fun StyleSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextHigh,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

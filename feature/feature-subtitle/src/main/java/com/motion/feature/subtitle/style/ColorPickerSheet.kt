import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet500
package com.motion.feature.subtitle.style


private val PresetColors = listOf(
    0xFFF5F5F5, 0xFFFFEB3B, 0xFFFF9800, 0xFFFF5722,
    0xFFE91E63, 0xFF9C27B0, 0xFF3F51B5, 0xFF2196F3,
    0xFF03A9F4, 0xFF00BCD4, 0xFF4CAF50, 0xFF8BC34A,
    0xFFCDDC39, 0xFF000000, 0xFF607D8B, 0xFF455A64,
)

/**
 * Text color picker with a preset swatch grid and a hue slider for custom
 * colors (ARGB Long as used by [com.motion.core.model.SubtitleStyle]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerSheet(
    selected: Long,
    onSelect: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var customColor by remember { mutableStateOf(selected.toColor()) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = androidx.compose.ui.graphics.Color(0xFF13141C)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
        ) {
            Text("Text color", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(14.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(PresetColors) { color ->
                    val colorValue = Color(color)
                    val isSelected = color.toLong() == selected
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colorValue)
                            .border(2.dp, if (isSelected) Cyan400 else Color.Transparent, CircleShape)
                            .clickable { onSelect(color) },
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Custom",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMid,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(customColor)
                        .border(2.dp, Ink700, CircleShape),
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "#%06X".format(customColor.toArgbInt()),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextHigh,
                    textAlign = TextAlign.End,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                )
            }
            Spacer(Modifier.height(8.dp))

            var hue by remember { mutableStateOf(android.graphics.Color.rgbToHsl(
                android.graphics.Color.red(customColor.toArgbInt()).toFloat(),
                android.graphics.Color.green(customColor.toArgbInt()).toFloat(),
                android.graphics.Color.blue(customColor.toArgbInt()).toFloat(),
            ).let { hsl -> hsl[0] }) }

            Slider(
                value = hue,
                onValueChange = { newHue ->
                    hue = newHue
                    val argb = hsvColor(newHue)
                    customColor = Color(argb)
                    onSelect(argb)
                },
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(
                    thumbColor = Cyan400,
                    activeTrackColor = Violet500,
                    inactiveTrackColor = Ink700,
                ),
            )
        }
    }
}

private fun Long.toColor(): Color = Color((this and 0xFFFFFFFFL).toInt())

private fun Color.toArgbInt(): Int = android.graphics.Color.argb(
    (this.alpha * 255).toInt(),
    (this.red * 255).toInt(),
    (this.green * 255).toInt(),
    (this.blue * 255).toInt(),
)

private fun hsvColor(hue: Float): Long {
    val hsv = floatArrayOf(
        hue.coerceIn(0f, 360f),
        0.8f,
        1f,
    )
    val rgb = android.graphics.Color.HSVToColor(hsv)
    return rgb.toLong() and 0xFFFFFFFFL
}
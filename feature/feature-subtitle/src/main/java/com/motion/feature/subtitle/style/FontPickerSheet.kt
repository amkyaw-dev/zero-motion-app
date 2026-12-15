package com.motion.feature.subtitle.style

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import com.motion.ui.theme.Violet500

private val Fonts = listOf(
    "sans-serif" to FontFamily.SansSerif,
    "sans-serif-condensed" to FontFamily.SansSerif,
    "serif" to FontFamily.Serif,
    "monospace" to FontFamily.Monospace,
    "cursive" to FontFamily.Cursive,
    "sans-serif-black" to FontFamily.SansSerif,
)

/**
 * Font family picker. Real deployments would resolve from a font directory;
 * this sheet offers the platform families installed on the system.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontPickerSheet(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = androidx.compose.ui.graphics.Color(0xFF13141C)) {
        Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 24.dp)) {
            Text("Choose font", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(Fonts) { (name, family) ->
                    val active = name == selected
                    androidx.compose.material3.Surface(
                        onClick = { onSelect(name) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) Violet500.copy(alpha = 0.18f) else Ink800,
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Ag",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = family,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (active) Violet400 else Color.White,
                            )
                            androidx.compose.foundation.layout.Spacer(Modifier.padding(start = 14.dp))
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (active) TextHigh else TextMid,
                                fontFamily = family,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxSpacer() = androidx.compose.foundation.layout.Spacer(Modifier.padding(0.dp))

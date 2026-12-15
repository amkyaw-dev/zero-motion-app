package com.motion.feature.subtitle.export

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionSlider
import com.motion.ui.components.Variant
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid

/**
 * Options for baking subtitles into the exported video frame (as opposed to a
 * sidecar file). The actual compositing runs through
 * [com.motion.core.export.subtitle.SubtitleBurnInExporter].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BurnInOptionsSheet(
    onDismiss: () -> Unit,
    onBurn: (densityScale: Float, outlineScale: Float) -> Unit,
) {
    var densityScale by remember { mutableStateOf(1.8f) }
    var outlineScale by remember { mutableStateOf(1.2f) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFF13141C)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
        ) {
            Text("Burn subtitles into video", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Captions are rasterised onto every frame during export — useful for sharing where players ignore sidecars.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMid,
            )
            Spacer(Modifier.height(14.dp))

            MotionSlider(
                label = "Text scale",
                value = densityScale,
                onValueChange = { densityScale = it },
                valueRange = 1f..3f,
                format = { "%.1f×".format(it) },
            )
            MotionSlider(
                label = "Outline scale",
                value = outlineScale,
                onValueChange = { outlineScale = it },
                valueRange = 0.5f..2f,
                format = { "%.1f×".format(it) },
            )

            Spacer(Modifier.height(14.dp))
            MotionButton(
                text = "Start burn-in export",
                variant = Variant.Primary,
                onClick = { onBurn(densityScale, outlineScale); onDismiss() },
            )
        }
    }
}
package com.motion.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.motion.feature.editor.components.EffectBrowser
import com.motion.feature.editor.components.KeyframeEditor
import com.motion.feature.editor.components.LayerListPanel
import com.motion.feature.editor.components.MaskEditor
import com.motion.feature.editor.components.PreviewCanvas
import com.motion.feature.editor.components.PropertiesPanel
import com.motion.feature.editor.components.TimelinePanel
import com.motion.feature.editor.components.Toolbar
import com.motion.core.imports.picker.rememberFilePickerLauncher
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.Variant
import com.motion.ui.theme.Black900
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink800
import com.motion.ui.theme.Ink850
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400

/**
 * Editor surface: toolbar, live preview, timeline, inspector tabs and the
 * subtitle / export hand-off. All interaction flows through [EditorIntent].
 */
@Composable
fun EditorScreen(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit,
    onBack: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenExport: () -> Unit,
) {
    val composition = state.composition
    val imagePicker = rememberFilePickerLauncher(onPicked = { uri ->
        uri?.let { onIntent(EditorIntent.ImportMedia(it)) }
    })
    val videoPicker = rememberFilePickerLauncher(onPicked = { uri ->
        uri?.let { onIntent(EditorIntent.ImportMedia(it)) }
    })

    Column(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Ink850, Black900, Black900)),
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Toolbar(
            title = state.project?.name ?: if (state.loading) "Loading…" else "Untitled",
            subtitle = composition?.let {
                "${it.width}×${it.height} · ${it.fps.toInt()} fps · ${state.layers.size} layer(s)"
            } ?: "No composition",
            isPlaying = state.isPlaying,
            showSafeFrame = state.showSafeFrame,
            useGpuPreview = state.useGpuPreview,
            onBack = onBack,
            onTogglePlayback = { onIntent(EditorIntent.TogglePlayback) },
            onAddLayer = { onIntent(EditorIntent.AddLayer(it)) },
            onImportImage = { imagePicker.launch(arrayOf("image/*")) },
            onImportVideo = { videoPicker.launch(arrayOf("video/*")) },
            onToggleSafeFrame = { onIntent(EditorIntent.ToggleSafeFrame) },
            onToggleGpuPreview = { onIntent(EditorIntent.ToggleGpuPreview) },
            onSubtitles = onOpenSubtitles,
            onExport = onOpenExport,
        )

        if (state.importing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                color = Cyan400,
            )
        }

        state.message?.let { message ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Ink700)
                    .clickable { onIntent(EditorIntent.DismissMessage) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelMedium,
                    color = Cyan400,
                    modifier = Modifier.weight(1f),
                )
                Text("dismiss", style = MaterialTheme.typography.labelSmall, color = TextMid)
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
        ) {
            Spacer(Modifier.height(4.dp))
            PreviewCanvas(state = state, onIntent = onIntent)
            Spacer(Modifier.height(10.dp))

            SurfaceCard {
                TimelinePanel(state = state, onIntent = onIntent, modifier = Modifier.padding(10.dp))
            }

            Spacer(Modifier.height(10.dp))
            PanelTabs(selected = state.panel, onSelect = { onIntent(EditorIntent.SelectPanel(it)) })
            Spacer(Modifier.height(8.dp))

            SurfaceCard {
                Box(Modifier.padding(12.dp)) {
                    when (state.panel) {
                        EditorPanel.Layers -> LayerListPanel(
                            layers = state.layers,
                            selectedLayerId = state.selectedLayerId,
                            onIntent = onIntent,
                        )
                        EditorPanel.Properties -> PropertiesPanel(
                            layer = state.selectedLayer,
                            composition = composition,
                            playheadMs = state.playheadMs,
                            onIntent = onIntent,
                        )
                        EditorPanel.Keyframes -> KeyframeEditor(
                            layer = state.selectedLayer,
                            playheadMs = state.playheadMs,
                            selectedProperty = state.selectedProperty,
                            onIntent = onIntent,
                        )
                        EditorPanel.Effects -> EffectBrowser(
                            layer = state.selectedLayer,
                            onIntent = onIntent,
                        )
                        EditorPanel.Masks -> MaskEditor(
                            layer = state.selectedLayer,
                            onIntent = onIntent,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MotionButton(
                    text = "Subtitles",
                    variant = Variant.Secondary,
                    icon = { MotionIcon(Icons.Rounded.Subtitles, null, tint = Violet400, size = 18) },
                    onClick = onOpenSubtitles,
                    modifier = Modifier.weight(1f),
                )
                MotionButton(
                    text = "Export",
                    variant = Variant.Primary,
                    icon = { MotionIcon(Icons.Rounded.IosShare, null, tint = Color.White, size = 18) },
                    onClick = onOpenExport,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SurfaceCard(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Ink800),
    ) {
        content()
    }
}

@Composable
private fun PanelTabs(selected: EditorPanel, onSelect: (EditorPanel) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Ink800)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        EditorPanel.entries.forEach { panel ->
            val active = panel == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) Ink700 else Color.Transparent)
                    .clickable { onSelect(panel) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = panel.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) TextHigh else TextMid,
                )
            }
        }
    }
}

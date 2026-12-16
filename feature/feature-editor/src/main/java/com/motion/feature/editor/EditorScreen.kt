package com.motion.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motion.core.imports.picker.rememberFilePickerLauncher
import com.motion.feature.editor.components.EffectBrowser
import com.motion.feature.editor.components.KeyframeEditor
import com.motion.feature.editor.components.LayerListPanel
import com.motion.feature.editor.components.MaskEditor
import com.motion.feature.editor.components.PreviewCanvas
import com.motion.feature.editor.components.PropertiesPanel
import com.motion.feature.editor.components.TimelinePanel
import com.motion.feature.editor.components.Toolbar
import com.motion.ui.components.MotionButton
import com.motion.ui.components.MotionIcon
import com.motion.ui.components.Variant
import com.motion.ui.theme.AccentSoft
import com.motion.ui.theme.Black900
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Hairline
import com.motion.ui.theme.Ink850
import com.motion.ui.theme.SurfaceCard
import com.motion.ui.theme.SurfaceSunken
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400

/**
 * Editor surface: toolbar, live preview, timeline, inspector and the subtitle /
 * export hand-off. Everything flows through [EditorIntent].
 *
 * Only this column scrolls — the panels below must not add their own vertical
 * scroll, otherwise Compose measures them with infinite height and throws.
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
            .background(Black900)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Toolbar(
            title = state.project?.name ?: if (state.loading) "Loading…" else "Untitled",
            subtitle = composition?.let {
                "${it.width}×${it.height} · ${it.fps.toInt()} fps · ${state.layers.size} layers"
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
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = Violet400,
                trackColor = SurfaceSunken,
            )
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
        ) {
            Spacer(Modifier.height(12.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, Hairline, RoundedCornerShape(18.dp))
                    .background(SurfaceSunken),
            ) {
                PreviewCanvas(state = state, onIntent = onIntent, modifier = Modifier.padding(6.dp))
            }

            state.message?.let { message ->
                Spacer(Modifier.height(10.dp))
                MessageBar(message) { onIntent(EditorIntent.DismissMessage) }
            }

            Spacer(Modifier.height(12.dp))
            Card {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "TIMELINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMid,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatTimecode(state.playheadMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Cyan400,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    TimelinePanel(state = state, onIntent = onIntent)
                }
            }

            Spacer(Modifier.height(12.dp))
            PanelTabs(selected = state.panel, onSelect = { onIntent(EditorIntent.SelectPanel(it)) })
            Spacer(Modifier.height(10.dp))

            Card {
                Column(Modifier.padding(14.dp)) {
                    InspectorHeader(state)
                    Spacer(Modifier.height(12.dp))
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

            Spacer(Modifier.height(14.dp))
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
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Hairline, RoundedCornerShape(16.dp))
            .background(SurfaceCard),
    ) {
        content()
    }
}

@Composable
private fun InspectorHeader(state: EditorState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(3.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Violet400),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = state.panel.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TextHigh,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = state.selectedLayer?.name ?: "no selection",
            style = MaterialTheme.typography.labelSmall,
            color = TextMid,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PanelTabs(selected: EditorPanel, onSelect: (EditorPanel) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Ink850)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        EditorPanel.entries.forEach { panel ->
            val active = panel == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (active) AccentSoft else Color.Transparent)
                    .clickable { onSelect(panel) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = panel.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Violet400 else TextMid,
                )
            }
        }
    }
}

@Composable
private fun MessageBar(message: String, onDismiss: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AccentSoft)
            .clickable(onClick = onDismiss)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = TextHigh,
            modifier = Modifier.weight(1f),
        )
        Text("OK", style = MaterialTheme.typography.labelSmall, color = Violet400)
    }
}

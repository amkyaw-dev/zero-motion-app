package com.motion.feature.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.motion.core.model.LayerType
import com.motion.ui.components.MotionIcon
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink700
import com.motion.ui.theme.Ink850
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Hairline
import com.motion.ui.theme.SurfaceCard
import com.motion.ui.theme.Violet400
import com.motion.ui.theme.Violet500

/** Editor app bar: navigation, layer creation, transport and export shortcuts. */
@Composable
fun Toolbar(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    showSafeFrame: Boolean,
    useGpuPreview: Boolean,
    onBack: () -> Unit,
    onTogglePlayback: () -> Unit,
    onAddLayer: (LayerType) -> Unit,
    onImportImage: () -> Unit,
    onImportVideo: () -> Unit,
    onToggleSafeFrame: () -> Unit,
    onToggleGpuPreview: () -> Unit,
    onSubtitles: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var addMenu by remember { mutableStateOf(false) }
    var overflow by remember { mutableStateOf(false) }

    Column(modifier.fillMaxWidth().background(Ink850)) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToolbarIcon(Icons.Rounded.ArrowBack, "Back", onBack)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextHigh, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextMid, maxLines = 1)
        }

        PlayButton(isPlaying = isPlaying, onClick = onTogglePlayback)

        Box {
            ToolbarIcon(Icons.Rounded.Add, "Add layer", { addMenu = true }, tint = Violet400)
            DropdownMenu(expanded = addMenu, onDismissRequest = { addMenu = false }) {
                DropdownMenuItem(
                    text = { Text("Import image…") },
                    leadingIcon = { MotionIcon(Icons.Rounded.AddPhotoAlternate, null, tint = Cyan400, size = 18) },
                    onClick = {
                        addMenu = false
                        onImportImage()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Import video…") },
                    leadingIcon = { MotionIcon(Icons.Rounded.VideoLibrary, null, tint = Violet400, size = 18) },
                    onClick = {
                        addMenu = false
                        onImportVideo()
                    },
                )
                LayerType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.menuLabel()) },
                        onClick = {
                            addMenu = false
                            onAddLayer(type)
                        },
                    )
                }
            }
        }

        Box {
            ToolbarIcon(Icons.Rounded.MoreVert, "More", { overflow = true })
            DropdownMenu(expanded = overflow, onDismissRequest = { overflow = false }) {
                DropdownMenuItem(
                    text = { Text(if (showSafeFrame) "Hide safe frame" else "Show safe frame") },
                    onClick = {
                        overflow = false
                        onToggleSafeFrame()
                    },
                )
                DropdownMenuItem(
                    text = { Text(if (useGpuPreview) "Use CPU preview" else "Use GPU preview") },
                    onClick = {
                        overflow = false
                        onToggleGpuPreview()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Subtitles") },
                    leadingIcon = { MotionIcon(Icons.Rounded.Subtitles, null, tint = Violet400, size = 18) },
                    onClick = {
                        overflow = false
                        onSubtitles()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Export") },
                    leadingIcon = { MotionIcon(Icons.Rounded.IosShare, null, tint = Cyan400, size = 18) },
                    onClick = {
                        overflow = false
                        onExport()
                    },
                )
            }
        }
    }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Hairline),
        )
    }
}

@Composable
private fun PlayButton(isPlaying: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Violet500)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        MotionIcon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = Color.White,
            size = 20,
        )
    }
}

@Composable
private fun ToolbarIcon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = TextHigh,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(38.dp)) {
        MotionIcon(imageVector, contentDescription, tint = tint, size = 20)
    }
}

private fun LayerType.menuLabel(): String = when (this) {
    LayerType.Shape -> "Shape layer"
    LayerType.Text -> "Text layer"
    LayerType.Image -> "Image layer"
    LayerType.Video -> "Video layer"
    LayerType.Null -> "Null (controller)"
}


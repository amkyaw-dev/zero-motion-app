package com.motion.feature.subtitle

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FormatAlignLeft
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motion.core.model.SubtitleAnchor
import com.motion.core.model.SubtitleCue
import com.motion.feature.subtitle.editing.CueTextEditor
import com.motion.feature.subtitle.editing.CueTimelineRuler
import com.motion.feature.subtitle.editing.CueTimingEditor
import com.motion.feature.subtitle.editing.KeyboardShortcuts
import com.motion.feature.subtitle.editing.NudgeButtons
import com.motion.feature.subtitle.export.SubtitleExportSheet
import com.motion.feature.subtitle.list.CueListPanel
import com.motion.feature.subtitle.style.ColorPickerSheet
import com.motion.feature.subtitle.style.FontPickerSheet
import com.motion.feature.subtitle.style.PositionGridSheet
import com.motion.feature.subtitle.style.SubtitleStylePanel
import com.motion.feature.subtitle.tools.AutoMergeDialog
import com.motion.feature.subtitle.tools.AutoSplitDialog
import com.motion.feature.subtitle.tools.SearchReplaceDialog
import com.motion.feature.subtitle.tools.TimeShiftDialog
import com.motion.feature.subtitle.tools.ValidationSheet
import com.motion.feature.subtitle.upload.EncodingConfirmDialog
import com.motion.feature.subtitle.upload.SubtitleUploadSheet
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
import com.motion.ui.theme.Violet200
import com.motion.ui.theme.Violet400
import com.motion.ui.theme.Violet500
import kotlinx.coroutines.delay

private val PreviewGradient = Brush.verticalGradient(
    listOf(Ink850, Color(0xFF1B1E2E), Black900),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleEditorScreen(
    viewModel: SubtitleEditorViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var menuOpen by remember { mutableStateOf(false) }
    var showCuesTab by remember { mutableStateOf(true) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: android.net.Uri? ->
        uri?.let { viewModel.onIntent(SubtitleEditorIntent.ImportUri(it)) }
    }

    val shortcuts = KeyboardShortcuts(state = state, onIntent = viewModel::onIntent)

    Box(Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black900)
            .navigationBarsPadding()
            .then(shortcuts),
    ) {
        EditorHeader(
            title = state.sourceFileName ?: state.track.name,
            format = state.track.format.name,
            cueCount = state.sortedCues.size,
            onClose = onClose,
            onImport = { filePicker.launch(arrayOf("text/*", "application/x-subrip", "text/vtt", "text/x-ssa")) },
            menuOpen = menuOpen,
            onMenuToggle = { menuOpen = !menuOpen },
            onMenuItem = { item ->
                menuOpen = false
                when (item) {
                    "Load sample" -> viewModel.onIntent(SubtitleEditorIntent.LoadSample)
                    "New track" -> commitBlankTrack(viewModel)
                }
            },
        )

        PreviewPanel(
            state = state,
            onTogglePlay = { viewModel.onIntent(SubtitleEditorIntent.TogglePlayback) },
        )

        EditorToolbar(
            state = state,
            onOpenStyle = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.Style)) },
            onOpenPosition = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.PositionGrid)) },
            onOpenManualTools = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.TimeShift)) },
            onOpenAutoTools = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.AutoSplit)) },
            onOpenFind = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.SearchReplace)) },
            onOpenValidation = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.Validation)) },
            onOpenExport = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.Export)) },
        )

        CuesTimelineTabs(showCues = showCuesTab, onChange = { showCuesTab = it })

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (showCuesTab) {
                CueListPanel(
                    cues = state.sortedCues,
                    selectedCueId = state.selectedCueId,
                    playheadMs = state.playheadMs,
                    onSelect = { viewModel.onIntent(SubtitleEditorIntent.SelectCue(it)) },
                    onDelete = { viewModel.onIntent(SubtitleEditorIntent.DeleteCue(it)) },
                    onDuplicate = { viewModel.onIntent(SubtitleEditorIntent.DuplicateCue(it)) },
                    onAdd = { viewModel.onIntent(SubtitleEditorIntent.AddCue()) },
                )
            } else {
                CueTimelineRuler(
                    cues = state.sortedCues,
                    trackDurationMs = state.track.durationMs.coerceAtLeast(1L),
                    playheadMs = state.playheadMs,
                    selectedCueId = state.selectedCueId,
                    onSeek = { viewModel.onIntent(SubtitleEditorIntent.SetPlayhead(it)) },
                    onSelect = { viewModel.onIntent(SubtitleEditorIntent.SelectCue(it)) },
                )
            }
        }

        AnimatedVisibility(
            visible = state.selectedCue != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            val cue = state.selectedCue ?: return@AnimatedVisibility
            SelectedCueEditor(
                cue = cue,
                playheadMs = state.playheadMs,
                onTextChange = { text -> viewModel.onIntent(SubtitleEditorIntent.UpdateCueText(cue.id, text)) },
                onTimingChange = { s, e -> viewModel.onIntent(SubtitleEditorIntent.UpdateCueTiming(cue.id, s, e)) },
                onNudge = { delta -> viewModel.onIntent(SubtitleEditorIntent.NudgeSelected(delta)) },
                onAdd = { viewModel.onIntent(SubtitleEditorIntent.AddCue()) },
                onDuplicate = { viewModel.onIntent(SubtitleEditorIntent.DuplicateCue(cue.id)) },
                onDelete = { viewModel.onIntent(SubtitleEditorIntent.DeleteCue(cue.id)) },
            )
        }
    }

    state.toast?.let { message ->
        ToastBadge(message) { viewModel.onIntent(SubtitleEditorIntent.ClearToast) }
    }

    // -- Sheets --------------------------------------------------------
    when (state.sheet) {
        SubtitleEditorState.Sheet.Upload -> SubtitleUploadSheet(
            state = state,
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
            onLoadSample = { viewModel.onIntent(SubtitleEditorIntent.LoadSample) },
            onPickFile = { filePicker.launch(arrayOf("text/*", "application/x-subrip", "text/vtt", "text/x-ssa")) },
        )
        SubtitleEditorState.Sheet.Style -> SubtitleStylePanel(
            state = state,
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
            onFonts = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.FontPicker)) },
            onColors = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.ColorPicker)) },
            onPosition = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.PositionGrid)) },
            onUpdate = { transform -> viewModel.onIntent(SubtitleEditorIntent.UpdateStyle(transform)) },
        )
        SubtitleEditorState.Sheet.FontPicker -> FontPickerSheet(
            selected = state.style.fontFamily,
            onSelect = { family -> viewModel.onIntent(SubtitleEditorIntent.UpdateStyle { it.copy(fontFamily = family) }) },
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.ColorPicker -> ColorPickerSheet(
            selected = state.style.fillColor,
            onSelect = { color -> viewModel.onIntent(SubtitleEditorIntent.UpdateStyle { it.copy(fillColor = color) }) },
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.PositionGrid -> PositionGridSheet(
            selected = state.style.anchor,
            onSelect = { anchor -> viewModel.onIntent(SubtitleEditorIntent.UpdateStyle { it.copy(anchor = anchor) }) },
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.TimeShift -> TimeShiftDialog(
            onApply = { offset -> viewModel.onIntent(SubtitleEditorIntent.ApplyTimeShift(offset)) },
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.Sync -> { /* SyncToolPanel wired via AutoSplit sheet entry for brevity */ }
        SubtitleEditorState.Sheet.AutoSplit -> AutoSplitDialog(
            onApply = { maxChars -> viewModel.onIntent(SubtitleEditorIntent.ApplyAutoSplit(maxChars)) },
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.AutoMerge -> AutoMergeDialog(
            onApply = { maxDur, maxChars -> viewModel.onIntent(SubtitleEditorIntent.ApplyAutoMerge(maxDur, maxChars)) },
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.SearchReplace -> SearchReplaceDialog(
            onApply = { find, replace, caseSensitive -> viewModel.onIntent(SubtitleEditorIntent.ApplySearchReplace(find, replace, caseSensitive)) },
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.Validation -> ValidationSheet(
            issues = state.validationIssues,
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
        )
        SubtitleEditorState.Sheet.Export, SubtitleEditorState.Sheet.BurnIn -> SubtitleExportSheet(
            state = state,
            onDismiss = { viewModel.onIntent(SubtitleEditorIntent.SetSheet(null)) },
            onExport = { format -> viewModel.onIntent(SubtitleEditorIntent.ExportSubtitles(format)) },
        )
        null -> Unit
    }

    state.pendingImport?.let { pending ->
        EncodingConfirmDialog(
            pending = pending,
            onConfirm = { encoding -> viewModel.onIntent(SubtitleEditorIntent.ConfirmImportEncoding(encoding)) },
            onCancel = { viewModel.onIntent(SubtitleEditorIntent.DismissImport) },
        )
    }
    }
}

@Composable
private fun BoxScope.ToastBadge(message: String, onClear: () -> Unit) {
    LaunchedEffect(message) {
        delay(2200L)
        onClear()
    }
    Surface(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 120.dp, start = 24.dp, end = 24.dp),
        shape = RoundedCornerShape(12.dp),
        color = Ink700,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = TextHigh,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

private fun commitBlankTrack(viewModel: SubtitleEditorViewModel) {
    viewModel.onIntent(
        SubtitleEditorIntent.Initialize(
            projectId = viewModel.state.value.projectId,
            track = com.motion.core.model.SubtitleTrack(name = "Untitled subtitles"),
        ),
    )
}

// --------------------------------------------------------------------------
// Header
// --------------------------------------------------------------------------

@Composable
private fun EditorHeader(
    title: String,
    format: String,
    cueCount: Int,
    onClose: () -> Unit,
    onImport: () -> Unit,
    menuOpen: Boolean,
    onMenuToggle: () -> Unit,
    onMenuItem: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink850)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MotionIcon(
            imageVector = Icons.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = TextHigh,
            size = 24,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Ink700)
                .padding(6.dp),
        )
        Box(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextHigh,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$cueCount cues · $format",
                style = MaterialTheme.typography.labelSmall,
                color = TextMid,
            )
        }
        EditorIconButton(Icons.Rounded.UploadFile, "Import", onImport, Cyan400)
        Box(Modifier.width(6.dp))
        Box {
            EditorIconButton(Icons.Rounded.MoreVert, "Menu", onMenuToggle, null)
            DropdownMenu(expanded = menuOpen, onDismissRequest = onMenuToggle) {
                DropdownMenuItem(text = { Text("Load sample") }, onClick = { onMenuItem("Load sample") })
                DropdownMenuItem(text = { Text("Clear all cues") }, onClick = { onMenuItem("New track") })
            }
        }
    }
}

@Composable
private fun EditorIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color?,
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Ink700,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)),
    ) {
        MotionIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: TextHigh,
            size = 22,
            modifier = Modifier.padding(8.dp),
        )
    }
}

// --------------------------------------------------------------------------
// Preview
// --------------------------------------------------------------------------

@Composable
private fun PreviewPanel(
    state: SubtitleEditorState,
    onTogglePlay: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(PreviewGradient),
    ) {
        // Subtle stage grid.
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.86f)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0F1016)),
        )

        // Live subtitle text.
        state.selectedCue?.let { cue ->
            SubtitleOverlayLabel(
                cue = cue,
                style = state.style,
                modifier = Modifier.align(anchorAlignment(state.style.anchor)),
            )
        }

        // Bottom-left timecode.
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x99000000))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = timecode(state.playheadMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = Cyan400,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                )
            }
        }

        // Play/pause.
        Surface(
            onClick = onTogglePlay,
            shape = RoundedCornerShape(22.dp),
            color = Violet500.copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
        ) {
            MotionIcon(
                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (state.isPlaying) "Pause" else "Play",
                tint = Color.White,
                size = 26,
                modifier = Modifier.padding(8.dp),
            )
        }
    }
}

@Composable
private fun SubtitleOverlayLabel(cue: SubtitleCue, style: com.motion.core.model.SubtitleStyle, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = cue.lines.joinToString("\n"),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = (style.fontSize * 0.55f).sp,
                color = Color(style.fillColor.toInt()).copy(alpha = 0.96f),
                fontWeight = if (style.effectiveWeight >= 600) FontWeight.Bold else FontWeight.Normal,
                lineHeight = (style.fontSize * 0.7f * style.lineSpacing).sp,
                textAlign = TextAlign.Center,
            ),
            color = Color(style.fillColor.toInt()),
        )
    }
}

private fun anchorAlignment(anchor: SubtitleAnchor): Alignment {
    return when (anchor) {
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
}

private fun timecode(ms: Long): String =
    com.motion.core.subtitle.timecode.TimecodeFormatter.format(
        ms,
        com.motion.core.subtitle.timecode.TimecodeFormatter.Format.SRT,
    )

// --------------------------------------------------------------------------
// Toolbar
// --------------------------------------------------------------------------

@Composable
private fun EditorToolbar(
    state: SubtitleEditorState,
    onOpenStyle: () -> Unit,
    onOpenPosition: () -> Unit,
    onOpenManualTools: () -> Unit,
    onOpenAutoTools: () -> Unit,
    onOpenFind: () -> Unit,
    onOpenValidation: () -> Unit,
    onOpenExport: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink800)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ToolChip(Icons.Rounded.Palette, "Style", onOpenStyle, accent = true)
        ToolChip(Icons.Rounded.FormatAlignLeft, "Position", onOpenPosition)
        ToolChip(Icons.Rounded.Timeline, "Tools", onOpenManualTools)
        ToolChip(Icons.Rounded.ImportExport, "Auto", onOpenAutoTools)
        ToolChip(Icons.Rounded.Search, "Find", onOpenFind)
        ToolChip(
            icon = Icons.Rounded.FactCheck,
            label = "Validate",
            onClick = onOpenValidation,
            badge = state.validationErrorCount + state.validationWarningCount,
        )
        ToolChip(Icons.Rounded.ContentCopy, "Export", onOpenExport)
    }
}

@Composable
private fun ToolChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    accent: Boolean = false,
    badge: Int = 0,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (accent) Violet500.copy(alpha = 0.22f) else Ink700,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MotionIcon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accent) Violet400 else TextHigh,
                size = 18,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (badge > 0) "$label $badge" else label,
                style = MaterialTheme.typography.labelMedium,
                color = if (accent) Violet200 else TextHigh,
            )
        }
    }
}

// --------------------------------------------------------------------------
// Cues / Timeline tab switcher
// --------------------------------------------------------------------------

@Composable
private fun CuesTimelineTabs(showCues: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink800)
            .padding(horizontal = 12.dp, vertical = 0.dp),
    ) {
        TabButton("Cues", selected = showCues) { onChange(true) }
        TabButton("Timeline", selected = !showCues) { onChange(false) }
    }
}

@Composable
private fun TabButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .padding(end = 18.dp)
            .then(
                Modifier
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .background(if (selected) Ink700 else Ink800)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
            .clickable(onClick = onClick),
    ) {
        val underlineColor = if (selected) Cyan400 else Color.Transparent
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TextHigh else TextMid,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(underlineColor),
        )
    }
}

// --------------------------------------------------------------------------
// Selected cue editor
// --------------------------------------------------------------------------

@Composable
private fun SelectedCueEditor(
    cue: SubtitleCue,
    playheadMs: Long,
    onTextChange: (String) -> Unit,
    onTimingChange: (Long, Long) -> Unit,
    onNudge: (Long) -> Unit,
    onAdd: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink850)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Cue ${cue.id.takeLast(4)}",
                style = MaterialTheme.typography.labelMedium,
                color = Violet400,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            MotionButton(
                text = "Duplicate",
                variant = Variant.Ghost,
                onClick = onDuplicate,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            )
            MotionButton(
                text = "Delete",
                variant = Variant.Ghost,
                onClick = onDelete,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        CueTextEditor(
            text = cue.lines.joinToString("\n"),
            onTextChange = onTextChange,
        )
        Spacer(Modifier.height(8.dp))
        CueTimingEditor(
            startMs = cue.startMs,
            endMs = cue.endMs,
            playheadMs = playheadMs,
            onTimingChange = onTimingChange,
        )
        Spacer(Modifier.height(6.dp))
        NudgeButtons(
            onNudge = onNudge,
            onAdd = onAdd,
            playheadMs = playheadMs,
        )
    }
}

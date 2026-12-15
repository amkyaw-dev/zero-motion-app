package com.motion.feature.subtitle.editing

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.motion.feature.subtitle.SubtitleEditorIntent
import com.motion.feature.subtitle.SubtitleEditorState

/**
 * Desktop-keyboard affordances layered over the touch UI. Ctrl/meta and Alt
 * combos are used so the shortcuts never collide with text entry fields:
 *
 *  - Ctrl/⌘ + Space      toggle playback
 *  - Ctrl/⌘ + N          add cue at playhead
 *  - Ctrl/⌘ + D          duplicate selected cue
 *  - Ctrl/⌘ + Backspace  delete selected cue
 *  - Ctrl/⌘ + S          open style drawer
 *  - Ctrl/⌘ + E          open export
 *  - Alt + ← / →         nudge selected cue by ±100 ms
 *  - Alt + ↑ / ↓         nudge selected cue by ±10 ms
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun KeyboardShortcuts(
    state: SubtitleEditorState,
    onIntent: (SubtitleEditorIntent) -> Unit,
    modifier: Modifier = Modifier,
): Modifier = modifier.onPreviewKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

    val ctrl = event.isCtrlPressed
    val alt = event.isAltPressed
    val selected = state.selectedCueId

    fun nudge(delta: Long): Boolean {
        if (selected != null) onIntent(SubtitleEditorIntent.NudgeSelected(delta))
        return selected != null
    }

    when {
        ctrl && event.key == Key.Spacebar -> {
            onIntent(SubtitleEditorIntent.TogglePlayback); true
        }
        ctrl && event.key == Key.N -> {
            onIntent(SubtitleEditorIntent.AddCue()); true
        }
        ctrl && event.key == Key.D -> {
            if (selected != null) onIntent(SubtitleEditorIntent.DuplicateCue(selected))
            selected != null
        }
        ctrl && event.key == Key.Backspace -> {
            if (selected != null) onIntent(SubtitleEditorIntent.DeleteCue(selected))
            selected != null
        }
        ctrl && event.key == Key.S -> {
            onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.Style)); true
        }
        ctrl && event.key == Key.E -> {
            onIntent(SubtitleEditorIntent.SetSheet(SubtitleEditorState.Sheet.Export)); true
        }
        alt && event.key == Key.DirectionRight -> nudge(100L)
        alt && event.key == Key.DirectionLeft -> nudge(-100L)
        alt && event.key == Key.DirectionUp -> nudge(10L)
        alt && event.key == Key.DirectionDown -> nudge(-10L)
        else -> false
    }
}

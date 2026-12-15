package com.motion.feature.subtitle.upload

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.feature.subtitle.PendingImport
import com.motion.feature.subtitle.SubtitleEditorIntent
import com.motion.ui.components.MotionButton
import com.motion.ui.components.Variant

/**
 * Shown when a subtitle file is not valid UTF-8. The parser already decoded it
 * (heuristic); ask the user which encoding to trust before committing.
 */
@Composable
fun EncodingConfirmDialog(
    pending: PendingImport,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Non-UTF-8 subtitle file") },
        text = {
            Column {
                Text(
                    text = "“${pending.fileName}” does not look like plain UTF-8 (detected ${pending.detectedEncoding}). Preview shows text via the detected encoding; applying traditionally keeps characters glyph-correct.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${pending.track.cues.size} cues \u00b7 ${pending.format}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        confirmButton = { },
        dismissButton = {
            Row {
                TextButton(onClick = onCancel) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                MotionButton(
                    text = "Use UTF-8",
                    variant = Variant.Secondary,
                    onClick = { onConfirm("UTF-8") },
                )
                TextButton(onClick = { onConfirm(pending.detectedEncoding) }) {
                    Text("Use ${pending.detectedEncoding}")
                }
            }
        },
    )
}

/** Convenience wiring for callers holding a view-model intent mapper. */
fun PendingImport.confirmIntent(encoding: String): SubtitleEditorIntent =
    SubtitleEditorIntent.ConfirmImportEncoding(encoding)

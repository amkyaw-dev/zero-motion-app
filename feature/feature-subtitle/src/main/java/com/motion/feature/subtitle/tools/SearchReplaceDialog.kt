package com.motion.feature.subtitle.tools

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.Variant

/**
 * Find & replace across all cue text with case-sensitivity.
 */
@Composable
fun SearchReplaceDialog(
    onApply: (String, String, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var find by remember { mutableStateOf("") }
    var replace by remember { mutableStateOf("") }
    var caseSensitive by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Search & replace") },
        text = {
            Column {
                OutlinedTextField(
                    value = find,
                    onValueChange = { find = it },
                    label = { Text("Find") },
                    singleLine = true,
                    modifier = Modifier.width(280.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = replace,
                    onValueChange = { replace = it },
                    label = { Text("Replace with") },
                    singleLine = true,
                    modifier = Modifier.width(280.dp),
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = caseSensitive, onCheckedChange = { caseSensitive = it })
                    Text("Case sensitive", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = { },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                MotionButton(
                    text = "Replace all",
                    variant = Variant.Primary,
                    onClick = {
                        onApply(find, replace, caseSensitive)
                        onDismiss()
                    },
                )
            }
        },
    )
}
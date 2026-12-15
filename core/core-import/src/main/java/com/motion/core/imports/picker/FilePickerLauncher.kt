package com.motion.core.imports.picker

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/**
 * Thin wrapper over [ActivityResultContracts.OpenDocument] so the UI module
 * stays free of raw launcher plumbing.
 */
@Composable
fun rememberFilePickerLauncher(
    onPicked: (Uri?) -> Unit,
    mimeTypes: Array<String> = DEFAULT_MIME_TYPES,
) = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
) { uri: Uri? -> onPicked(uri) }

val DEFAULT_MIME_TYPES = arrayOf(
    "application/x-subrip",   // .srt
    "text/vtt",               // .vtt
    "text/x-ssa",             // .ass / .ssa
    "text/plain",             // fallback for providers that mislabel
    "image/*",
    "video/*",
)
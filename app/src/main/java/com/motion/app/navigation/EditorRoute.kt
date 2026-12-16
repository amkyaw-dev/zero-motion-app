package com.motion.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.motion.feature.editor.EditorScreen
import com.motion.feature.editor.EditorViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditorRoute(
    projectId: String,
    onBack: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenExport: () -> Unit,
) {
    val viewModel: EditorViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    LaunchedEffect(projectId) { viewModel.load(projectId) }
    EditorScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onOpenSubtitles = onOpenSubtitles,
        onOpenExport = onOpenExport,
    )
}
package com.motion.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.motion.feature.subtitle.SubtitleEditorIntent
import com.motion.feature.subtitle.SubtitleEditorScreen
import com.motion.feature.subtitle.SubtitleEditorViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SubtitleRoute(
    projectId: String,
    onClose: () -> Unit,
) {
    val viewModel: SubtitleEditorViewModel = koinViewModel()
    LaunchedEffect(projectId) {
        viewModel.onIntent(SubtitleEditorIntent.Initialize(projectId))
    }
    SubtitleEditorScreen(viewModel = viewModel, onClose = onClose)
}
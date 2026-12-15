package com.motion.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.motion.feature.export.ExportScreen
import com.motion.feature.export.ExportViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExportRoute(
    projectId: String,
    onBack: () -> Unit,
) {
    val viewModel: ExportViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    LaunchedEffect(projectId) { viewModel.load(projectId) }
    ExportScreen(
        state = state,
        onBack = onBack,
        onConfigChange = viewModel::updateConfig,
        onStartExport = { viewModel.requestExport(projectId) },
        onDismissMessage = viewModel::clearMessage,
    )
}
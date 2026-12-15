package com.motion.feature.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motion.feature.projects.molecules.NewProjectSheet
import com.motion.feature.projects.molecules.ProjectCard
import com.motion.ui.components.MotionButton
import com.motion.ui.components.Variant
import com.motion.ui.theme.Black900
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.Ink850
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid
import com.motion.ui.theme.Violet400
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProjectsScreen(
    onOpenEditor: (String) -> Unit,
    onOpenSubtitles: (String) -> Unit,
    viewModel: ProjectsViewModel = koinViewModel(),
) {
    val projects by viewModel.projects.collectAsState()
    var showNewSheet by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Black900)
            .navigationBarsPadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            ProjectsHeader(
                projectCount = projects.size,
                onNew = { showNewSheet = true },
            )

            if (projects.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    ) {
                        Text(
                            text = "Start your first motion",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextHigh,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Create a project, then add layers, effects and a subtitle track.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMid,
                        )
                        Spacer(Modifier.height(18.dp))
                        MotionButton(
                            text = "New project",
                            variant = Variant.Primary,
                            onClick = { showNewSheet = true },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Text(
                            text = "RECENT PROJECTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Violet400,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                    items(projects, key = { it.id }) { project ->
                        ProjectCard(
                            project = project,
                            onClick = { onOpenEditor(project.id) },
                            onOpenSubtitles = { onOpenSubtitles(project.id) },
                        )
                    }
                }
            }
        }
    }

    if (showNewSheet) {
        NewProjectSheet(
            onDismiss = { showNewSheet = false },
            onCreate = { name ->
                viewModel.createProject(name) { projectId ->
                    onOpenEditor(projectId)
                }
            },
        )
    }
}

@Composable
private fun ProjectsHeader(
    projectCount: Int,
    onNew: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Ink850)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Zero Motion",
                style = MaterialTheme.typography.headlineSmall,
                color = TextHigh,
            )
            Text(
                text = "$projectCount project${if (projectCount == 1) "" else "s"}",
                style = MaterialTheme.typography.labelSmall,
                color = Cyan400,
            )
        }
        MotionButton(
            text = "New",
            variant = Variant.Primary,
            onClick = onNew,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}
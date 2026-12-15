package com.motion.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.motion.feature.projects.ProjectsScreen

/** Route table for the app's primary navigation graph. */
object Routes {
    const val PROJECTS = "projects"
    const val EDITOR = "editor/{projectId}"
    const val SUBTITLE = "subtitle/{projectId}"
    const val EXPORT = "export/{projectId}"

    fun editor(projectId: String) = "editor/$projectId"
    fun subtitle(projectId: String) = "subtitle/$projectId"
    fun export(projectId: String) = "export/$projectId"
}

@Composable
fun AppNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.PROJECTS) {
        composable(Routes.PROJECTS) {
            ProjectsScreen(
                onOpenEditor = { navController.navigate(Routes.editor(it)) },
                onOpenSubtitles = { navController.navigate(Routes.subtitle(it)) },
            )
        }
        composable(
            route = Routes.EDITOR,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId").orEmpty()
            EditorRoute(
                projectId = projectId,
                onBack = { navController.popBackStack() },
                onOpenSubtitles = { navController.navigate(Routes.subtitle(projectId)) },
                onOpenExport = { navController.navigate(Routes.export(projectId)) },
            )
        }
        composable(
            route = Routes.SUBTITLE,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId").orEmpty()
            SubtitleRoute(
                projectId = projectId,
                onClose = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.EXPORT,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId").orEmpty()
            ExportRoute(
                projectId = projectId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
package com.motion.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.motion.app.di.appModule
import com.motion.feature.export.ExportScreen
import com.motion.feature.export.ExportViewModel
import com.motion.feature.projects.ProjectsScreen
import com.motion.feature.subtitle.SubtitleEditorScreen
import com.motion.feature.subtitle.SubtitleEditorViewModel
import com.motion.ui.theme.MotionTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Composes every top-level screen so layout crashes surface in CI. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScreenSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                androidContext(ApplicationProvider.getApplicationContext())
                modules(appModule)
            }
        }
    }

    @After
    fun tearDown() = Unit

    @Test
    fun projectsScreenComposes() {
        composeRule.setContent {
            MotionTheme {
                ProjectsScreen(onOpenEditor = {}, onOpenSubtitles = {})
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun subtitleEditorComposes() {
        val viewModel = GlobalContext.get().get<SubtitleEditorViewModel>()
        composeRule.setContent {
            MotionTheme {
                SubtitleEditorScreen(viewModel = viewModel, onClose = {})
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun exportScreenComposes() {
        composeRule.setContent {
            MotionTheme {
                ExportScreen(
                    state = ExportViewModel.UiState(projectName = "Smoke"),
                    onBack = {},
                    onConfigChange = { it },
                )
            }
        }
        composeRule.waitForIdle()
    }
}

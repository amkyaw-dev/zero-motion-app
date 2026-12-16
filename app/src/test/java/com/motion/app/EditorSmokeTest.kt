package com.motion.app

import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.motion.app.di.appModule
import com.motion.core.model.Composition
import com.motion.core.model.LayerType
import com.motion.core.model.Project
import com.motion.core.model.SubtitleTrack
import com.motion.core.storage.ProjectRepository
import com.motion.feature.editor.EditorIntent
import com.motion.feature.editor.EditorViewModel
import com.motion.feature.editor.EditorState
import com.motion.feature.editor.EditorScreen
import com.motion.ui.theme.MotionTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class EditorSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                androidContext(ApplicationProvider.getApplicationContext())
                modules(appModule)
            }
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun awaitState(viewModel: EditorViewModel, predicate: (EditorState) -> Boolean) {
        repeat(80) {
            shadowOf(Looper.getMainLooper()).idle()
            if (predicate(viewModel.state.value)) return
            Thread.sleep(50)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun editorReducesIntentsAndComposes() = runBlocking {
        val koin = GlobalContext.get()
        val repository = koin.get<ProjectRepository>()
        val now = System.currentTimeMillis()
        val composition = Composition(id = "comp-$now", name = "Main", subtitleTrack = SubtitleTrack(id = "sub-$now"))
        repository.upsert(
            Project(
                id = "proj-$now",
                name = "Smoke",
                createdAt = now,
                updatedAt = now,
                activeCompositionId = composition.id,
                compositions = listOf(composition),
            ),
        )

        val viewModel = koin.get<EditorViewModel>()
        viewModel.load("proj-$now")
        awaitState(viewModel) { it.project != null }

        var state: EditorState = viewModel.state.value
        check(state.project != null) { "project not loaded: loading=${state.loading} message=${state.message} id=${state.projectId}" }
        check(state.layers.size == 2) { "expected seeded layers, got ${state.layers.size} (loading=${state.loading})" }

        val layerId = state.selectedLayerId!!
        listOf(
            EditorIntent.AddLayer(LayerType.Shape),
            EditorIntent.SetPropertyValue(layerId, com.motion.feature.editor.AnimatableProperty.PositionX, 100f),
            EditorIntent.SetKeyframe(layerId, com.motion.feature.editor.AnimatableProperty.Opacity, 0L, 0.5f),
            EditorIntent.AddEffect(layerId, com.motion.core.model.EffectType.Glow),
            EditorIntent.AddMask(layerId),
            EditorIntent.StepFrames(2),
            EditorIntent.Seek(1_000L),
            EditorIntent.DuplicateLayer(layerId),
            EditorIntent.MoveLayer(layerId, -1),
            EditorIntent.ToggleLayerEnabled(layerId),
        ).forEach { viewModel.onIntent(it) }
        awaitState(viewModel) { it.layers.size == 4 }
        state = viewModel.state.value
        check(state.layers.size == 4) { "layer count ${state.layers.size}" }

        composeRule.setContent {
            MotionTheme {
                EditorScreen(
                    state = state,
                    onIntent = {},
                    onBack = {},
                    onOpenSubtitles = {},
                    onOpenExport = {},
                )
            }
        }
        composeRule.waitForIdle()
    }
}

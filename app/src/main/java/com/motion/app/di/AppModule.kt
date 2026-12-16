package com.motion.app.di

import com.motion.core.imports.ImportManager
import com.motion.core.media.ImageDecoder
import com.motion.core.media.VideoDecoder
import com.motion.core.storage.AssetManager
import com.motion.core.storage.ProjectRepository
import com.motion.core.storage.SubtitleAssetStore
import com.motion.core.storage.db.ProjectDatabase
import com.motion.core.subtitle.SubtitleRepository
import com.motion.feature.editor.EditorViewModel
import com.motion.feature.export.ExportViewModel
import com.motion.feature.projects.ProjectsViewModel
import com.motion.feature.subtitle.SubtitleEditorViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single { ProjectDatabase.get(androidContext()) }
    single { get<ProjectDatabase>().projectDao() }
    single { get<ProjectDatabase>().subtitleDao() }
    single { get<ProjectDatabase>().assetDao() }

    single { SubtitleRepository() }
    single { ImportManager(androidContext(), get()) }
    single { SubtitleAssetStore(androidContext(), get(), get()) }
    single { ProjectRepository(get()) }
    single { AssetManager(androidContext(), get()) }
    single { ImageDecoder(androidContext()) }
    single { VideoDecoder(androidContext()) }

    viewModel { ProjectsViewModel(get()) }
    viewModel { EditorViewModel(get(), get(), get(), get(), get()) }
    viewModel { SubtitleEditorViewModel(get(), get(), get()) }
    viewModel { ExportViewModel(get(), get()) }
}
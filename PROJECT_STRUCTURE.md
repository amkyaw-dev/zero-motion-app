# Zero Motion — Project Structure (as requested)

This file stores the requested project structure verbatim, plus the mapping to
what the repository contains today. Detailed per-file status lives in
[`docs/architecture.md`](docs/architecture.md).

---

## 1. Requested structure (မူရင်း)

```text
zero-motion-app/
│
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/libs.versions.toml
│
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/sample.jpg
│       ├── java/com/motion/app/
│       │   ├── MotionApp.kt
│       │   ├── MainActivity.kt
│       │   └── di/AppModule.kt
│       └── res/values/
│
├── core/
│   │
│   ├── core-model/                                    # 🆕 Subtitle models ထည့်
│   │   └── src/main/java/com/motion/core/model/
│   │       ├── Project.kt
│   │       ├── Composition.kt
│   │       ├── Layer.kt
│   │       ├── ImageLayer.kt
│   │       ├── TextLayer.kt
│   │       ├── ShapeLayer.kt
│   │       ├── VideoLayer.kt
│   │       ├── NullLayer.kt
│   │       ├── Transform.kt
│   │       ├── Keyframe.kt
│   │       ├── Property.kt
│   │       ├── Easing.kt
│   │       ├── Effect.kt
│   │       ├── Mask.kt
│   │       ├── BlendMode.kt
│   │       ├── SubtitleTrack.kt                       # 🆕
│   │       ├── SubtitleCue.kt                         # 🆕
│   │       ├── SubtitleStyle.kt                       # 🆕
│   │       └── SubtitleFormat.kt                      # 🆕 SRT/VTT/ASS enum
│   │
│   ├── core-engine/
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/motion/core/engine/
│   │       ├── RenderContext.kt
│   │       ├── RenderTarget.kt
│   │       ├── RenderGraph.kt
│   │       ├── CompositionRenderer.kt
│   │       ├── TextureLoader.kt
│   │       ├── gl/
│   │       │   ├── GLShader.kt
│   │       │   ├── GLProgram.kt
│   │       │   ├── GLTexture.kt
│   │       │   ├── GLFramebuffer.kt
│   │       │   └── shaders/
│   │       │       ├── compositing.glsl
│   │       │       ├── blur.glsl
│   │       │       ├── color_adjust.glsl
│   │       │       ├── glow.glsl
│   │       │       └── subtitle_outline.glsl          # 🆕 outline/shadow shader
│   │       ├── compositor/
│   │       │   ├── LayerShaderProgram.kt
│   │       │   ├── LayerCompositor.kt
│   │       │   ├── MaskRenderer.kt
│   │       │   ├── MatrixUtil.kt
│   │       │   └── SubtitleRenderer.kt                # 🆕 cue → texture → quad
│   │       └── subtitle/                              # 🆕
│   │           ├── SubtitleTextureCache.kt
│   │           └── SubtitleLayoutEngine.kt            # wrap, anchor, box layout
│   │
│   ├── core-animation/
│   │   └── src/main/java/com/motion/core/animation/
│   │       ├── Timeline.kt
│   │       ├── AnimationTrack.kt
│   │       ├── KeyframeEvaluator.kt
│   │       ├── Interpolator.kt
│   │       └── easing/
│   │           ├── LinearEasing.kt
│   │           ├── BezierEasing.kt
│   │           └── EasingPresets.kt
│   │
│   ├── core-media/
│   │   └── src/main/java/com/motion/core/media/
│   │       ├── ImageDecoder.kt
│   │       ├── VideoDecoder.kt
│   │       ├── AudioDecoder.kt
│   │       ├── TextRenderer.kt
│   │       ├── FontManager.kt
│   │       └── cache/
│   │           ├── TextureCache.kt
│   │           └── FrameCache.kt
│   │
│   ├── core-subtitle/                                 # 🆕🆕🆕 SRT System
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/motion/core/subtitle/
│   │       ├── SubtitleRepository.kt                  # entry point
│   │       ├── SubtitleConstants.kt
│   │       ├── parser/
│   │       │   ├── SubtitleParser.kt                  # interface
│   │       │   ├── SrtParser.kt                       # .srt ဖတ်
│   │       │   ├── VttParser.kt                       # .vtt (WebVTT)
│   │       │   ├── AssParser.kt                       # .ass/.ssa
│   │       │   ├── ParserRegistry.kt
│   │       │   └── ParserException.kt
│   │       ├── serializer/
│   │       │   ├── SubtitleSerializer.kt
│   │       │   ├── SrtSerializer.kt                   # .srt ပြန်ရေး
│   │       │   └── VttSerializer.kt
│   │       ├── timecode/
│   │       │   ├── TimecodeFormatter.kt               # "00:00:01,500" ↔ ms
│   │       │   ├── TimecodeParser.kt
│   │       │   └── FpsTimecodeConverter.kt            # frame ↔ ms
│   │       ├── encoding/
│   │       │   ├── CharsetDetector.kt                 # UTF-8 / UTF-16 / ANSI
│   │       │   └── BomStripper.kt
│   │       ├── validation/
│   │       │   ├── SubtitleValidator.kt               # overlap, gap, too short
│   │       │   └── ValidationIssue.kt
│   │       └── operations/                            # 🆕 Editing helpers
│   │           ├── SubtitleEditor.kt                  # cue add/remove/edit
│   │           ├── TimeShiftOperation.kt              # +offset to all cues
│   │           ├── AutoSplitOperation.kt              # long line → split
│   │           ├── AutoMergeOperation.kt              # short cues merge
│   │           ├── SyncOperation.kt                   # align to audio marker
│   │           └── SearchReplaceOperation.kt
│   │
│   ├── core-import/                                   # 🆕🆕🆕 File upload
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/motion/core/imports/
│   │       ├── ImportManager.kt
│   │       ├── ImportResult.kt
│   │       ├── picker/
│   │       │   ├── FilePickerLauncher.kt              # ActivityResultContracts
│   │       │   ├── DocumentReader.kt                  # SAF → InputStream
│   │       │   └── UriMetadataReader.kt               # name, size, mime
│   │       ├── subtitle/
│   │       │   └── SrtImportHandler.kt                # pick → parse → track
│   │       └── media/
│   │           └── MediaImportHandler.kt
│   │
│   ├── core-export/
│   │   └── src/main/java/com/motion/core/export/
│   │       ├── ExportEngine.kt
│   │       ├── ExportConfig.kt
│   │       ├── VideoEncoder.kt
│   │       ├── AudioEncoder.kt
│   │       ├── Muxer.kt
│   │       └── subtitle/
│   │           ├── SubtitleBurnInExporter.kt          # burn subtitles into video
│   │           └── SubtitleSidecarExporter.kt         # .srt file export
│   │
│   ├── core-storage/
│   │   └── src/main/java/com/motion/core/storage/
│   │       ├── ProjectSerializer.kt
│   │       ├── ProjectRepository.kt
│   │       ├── AssetManager.kt
│   │       ├── SubtitleAssetStore.kt                  # 🆕 save .srt per project
│   │       └── db/
│   │           ├── ProjectDatabase.kt
│   │           ├── ProjectDao.kt
│   │           ├── SubtitleDao.kt                     # 🆕
│   │           └── ProjectEntity.kt
│   │
│   └── core-common/
│       └── src/main/java/com/motion/core/common/
│           ├── Dispatchers.kt
│           ├── Result.kt
│           └── extensions/FloatExtensions.kt
│
├── feature/
│   │
│   ├── feature-editor/
│   │   └── src/main/java/com/motion/feature/editor/
│   │       ├── EditorScreen.kt
│   │       ├── EditorViewModel.kt
│   │       ├── EditorState.kt
│   │       ├── EditorIntent.kt
│   │       └── components/
│   │           ├── PreviewCanvas.kt
│   │           ├── PreviewSurfaceView.kt
│   │           ├── TimelinePanel.kt
│   │           ├── LayerListPanel.kt
│   │           ├── PropertiesPanel.kt
│   │           ├── KeyframeEditor.kt
│   │           ├── EffectBrowser.kt
│   │           ├── MaskEditor.kt
│   │           ├── TransformGizmo.kt
│   │           ├── Toolbar.kt
│   │           └── SubtitleOverlay.kt                 # 🆕 preview overlay
│   │
│   ├── feature-subtitle/                              # 🆕🆕🆕 Subtitle Editor UI
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/motion/feature/subtitle/
│   │       ├── SubtitleEditorScreen.kt                # main screen
│   │       ├── SubtitleEditorViewModel.kt
│   │       ├── SubtitleEditorState.kt
│   │       ├── SubtitleEditorIntent.kt
│   │       ├── upload/
│   │       │   ├── SubtitleUploadSheet.kt             # bottom sheet upload
│   │       │   ├── UploadProgressState.kt
│   │       │   └── EncodingConfirmDialog.kt
│   │       ├── list/
│   │       │   ├── CueListPanel.kt                    # cue အစီအစဉ်
│   │       │   ├── CueListItem.kt
│   │       │   └── CueListFilter.kt
│   │       ├── editing/
│   │       │   ├── CueTextEditor.kt                   # text input
│   │       │   ├── CueTimingEditor.kt                 # in/out time
│   │       │   ├── CueTimelineRuler.kt                # visual timing
│   │       │   ├── NudgeButtons.kt                    # ±10ms / ±100ms
│   │       │   └── KeyboardShortcuts.kt
│   │       ├── style/
│   │       │   ├── SubtitleStylePanel.kt              # font, color, outline
│   │       │   ├── FontPickerSheet.kt
│   │       │   ├── ColorPickerSheet.kt
│   │       │   └── PositionGrid.kt                    # 9-point anchor
│   │       ├── tools/
│   │       │   ├── TimeShiftDialog.kt                 # global offset
│   │       │   ├── SyncToolPanel.kt                   # align with markers
│   │       │   ├── AutoSplitDialog.kt
│   │       │   ├── AutoMergeDialog.kt
│   │       │   ├── SearchReplaceDialog.kt
│   │       │   └── ValidationPanel.kt                 # issues list
│   │       └── export/
│   │           ├── SubtitleExportDialog.kt            # export .srt / .vtt
│   │           └── BurnInOptionsSheet.kt
│   │
│   ├── feature-projects/
│   │   └── src/main/java/com/motion/feature/projects/
│   │       ├── ProjectsScreen.kt
│   │       └── ProjectsViewModel.kt
│   │
│   └── feature-export/
│       └── src/main/java/com/motion/feature/export/
│           ├── ExportScreen.kt
│           └── ExportViewModel.kt
│
├── ui/
│   └── src/main/java/com/motion/ui/
│       ├── theme/
│       │   ├── Color.kt
│       │   ├── Theme.kt
│       │   └── Type.kt
│       └── components/
│           ├── MotionButton.kt
│           ├── MotionSlider.kt
│           ├── MotionIcon.kt
│           ├── TimecodePicker.kt                      # 🆕 HH:MM:SS,mmm picker
│           └── WheelPicker.kt                         # 🆕 wheel scroll picker
│
└── docs/
    ├── architecture.md
    ├── project-format.md
    ├── subtitle-format.md                             # 🆕
    └── roadmap.md
```

---

## 2. Mapping to the repository

| Status | Count | Meaning |
| --- | --- | --- |
| ✅ | 146 | File exists at the requested path |
| ◐ | 10 | Content exists, merged into another file or renamed |
| ⛔ | 10 | Not written yet |

### ◐ merged / renamed (content present)

| Requested | Actual |
| --- | --- |
| `core-model/Project.kt` | inside `Composition.kt` |
| `core-model/ImageLayer.kt` | inside `Layer.kt` |
| `core-model/TextLayer.kt` | inside `Layer.kt` |
| `core-model/ShapeLayer.kt` | inside `Layer.kt` |
| `core-model/VideoLayer.kt` | inside `Layer.kt` |
| `core-model/NullLayer.kt` | inside `Layer.kt` |
| `feature-subtitle/style/PositionGrid.kt` | `PositionGridSheet.kt` |
| `feature-subtitle/tools/ValidationPanel.kt` | `ValidationSheet.kt` |
| `feature-subtitle/export/SubtitleExportDialog.kt` | `SubtitleExportSheet.kt` |
| `feature-subtitle/upload/UploadProgressState.kt` | inside `SubtitleEditorState.kt` |

### ⛔ not written yet

| Requested | Note |
| --- | --- |
| `feature-editor/components/TimelinePanel.kt` | pending |
| `feature-editor/components/LayerListPanel.kt` | pending |
| `feature-editor/components/PropertiesPanel.kt` | pending |
| `feature-editor/components/KeyframeEditor.kt` | pending |
| `feature-editor/components/EffectBrowser.kt` | pending |
| `feature-editor/components/MaskEditor.kt` | pending |
| `docs/project-format.md` | pending |
| `docs/subtitle-format.md` | pending |
| `docs/roadmap.md` | pending |
| `EditorViewModel` / `EditorScreen` wiring | still on the old single-screen state |

### ➕ extras (not in the requested structure)

`app/navigation/` (AppNavGraph, EditorRoute, ExportRoute, SubtitleRoute),
`core-engine/gl/shaders/Shaders.kt`, `core-storage/db/AssetDao.kt` +
`AssetEntity`, `docs/banner.png`, `docs/app-icon.png`, `AGENTS.md`,
`.github/workflows/android.yml`, Gradle wrapper.

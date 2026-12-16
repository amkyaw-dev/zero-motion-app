# Zero Motion — Architecture & Project Structure

This is the canonical record of the module/file structure requested for Zero
Motion, compared against what exists in the repository today.

Legend:

- ✅ present at the requested path
- ◐ content present, but merged into another file or renamed
- ⛔ not written yet

Last audited: 2026-12-15 (commit `9d72e38` + local editor work in progress).

---

## 1. Target tree

```text
zero-motion-app/
├── settings.gradle.kts                                  ✅
├── build.gradle.kts                                     ✅
├── gradle.properties                                    ✅
├── gradle/libs.versions.toml                            ✅
├── gradlew / gradlew.bat / gradle/wrapper/              ✅  (Gradle 8.9)
│
├── app/
│   ├── build.gradle.kts                                 ✅
│   └── src/main/
│       ├── AndroidManifest.xml                          ✅
│       ├── assets/sample.jpg                            ✅
│       ├── java/com/motion/app/
│       │   ├── MotionApp.kt                             ✅
│       │   ├── MainActivity.kt                          ✅
│       │   └── di/AppModule.kt                          ✅
│       ├── navigation/                                  ➕ extra: AppNavGraph, EditorRoute,
│       │                                                   ExportRoute, SubtitleRoute
│       └── res/values/ + mipmap-*/                      ✅  (adaptive launcher icon, 20 PNGs)
│
├── core/
│   ├── core-model/                                      ✅  (13 files)
│   │   ├── Project.kt                                   ◐  inside Composition.kt
│   │   ├── Composition.kt                               ✅
│   │   ├── Layer.kt                                     ✅
│   │   ├── ImageLayer.kt                                ◐  inside Layer.kt
│   │   ├── TextLayer.kt                                 ◐  inside Layer.kt
│   │   ├── ShapeLayer.kt                                ◐  inside Layer.kt
│   │   ├── VideoLayer.kt                                ◐  inside Layer.kt
│   │   ├── NullLayer.kt                                 ◐  inside Layer.kt
│   │   ├── Transform.kt / Keyframe.kt / Property.kt      ✅
│   │   ├── Easing.kt / Effect.kt / Mask.kt / BlendMode.kt ✅
│   │   └── SubtitleTrack / SubtitleCue / SubtitleStyle / SubtitleFormat ✅
│   │
│   ├── core-engine/                                     ✅  (16 Kotlin + 5 GLSL)
│   │   ├── RenderContext / RenderTarget / RenderGraph   ✅
│   │   ├── CompositionRenderer / TextureLoader          ✅
│   │   ├── gl/ GLShader · GLProgram · GLTexture · GLFramebuffer ✅
│   │   ├── gl/shaders/ compositing · blur · color_adjust · glow · subtitle_outline (.glsl) ✅
│   │   │   └── Shaders.kt                               ➕ extra wrapper
│   │   ├── compositor/ LayerShaderProgram · LayerCompositor · MaskRenderer ·
│   │   │                MatrixUtil · SubtitleRenderer    ✅
│   │   └── subtitle/ SubtitleTextureCache · SubtitleLayoutEngine ✅
│   │
│   ├── core-animation/                                  ✅  (7 files)
│   ├── core-media/                                      ✅  (7 files)
│   ├── core-subtitle/                                   ✅  (24 files: parser ×3 + registry,
│   │                                                       serializer ×3, timecode ×3, encoding ×2,
│   │                                                       validation ×2, operations ×6)
│   ├── core-import/                                     ✅  (7 files)
│   ├── core-export/                                     ✅  (7 files)
│   ├── core-storage/                                    ✅  (8 files + AssetDao extra)
│   └── core-common/                                     ✅  (3 files)
│
├── feature/
│   ├── feature-editor/                                  ◐  9 of 15 files
│   │   ├── EditorScreen.kt                              ✅  (old single-screen layout)
│   │   ├── EditorViewModel.kt                           ✅  (old UiState, rewrite pending)
│   │   ├── EditorState.kt                               ✅  new
│   │   ├── EditorIntent.kt                              ✅  new
│   │   └── components/
│   │       ├── PreviewCanvas.kt                         ✅  new — live CPU preview + safe frame
│   │       ├── PreviewSurfaceView.kt                    ✅  new — GL ES 3.0 surface
│   │       ├── TransformGizmo.kt                        ✅  new — drag / pinch / rotate
│   │       ├── Toolbar.kt                               ✅  new — add layer, transport, overflow
│   │       ├── SubtitleOverlay.kt                       ✅  new — live cue burn-in
│   │       ├── TimelinePanel.kt                         ⛔
│   │       ├── LayerListPanel.kt                        ⛔
│   │       ├── PropertiesPanel.kt                       ⛔
│   │       ├── KeyframeEditor.kt                        ⛔
│   │       ├── EffectBrowser.kt                         ⛔
│   │       └── MaskEditor.kt                            ⛔
│   │
│   ├── feature-subtitle/                                ✅  22 of 26 files
│   │   ├── SubtitleEditorScreen / ViewModel / State / Intent ✅
│   │   ├── upload/ SubtitleUploadSheet · EncodingConfirmDialog ✅
│   │   │   └── UploadProgressState.kt                   ◐  inside SubtitleEditorState.kt
│   │   ├── list/ CueListPanel · CueListItem · CueListFilter ✅
│   │   ├── editing/ CueTextEditor · CueTimingEditor · CueTimelineRuler ·
│   │   │            NudgeButtons · KeyboardShortcuts      ✅
│   │   ├── style/ SubtitleStylePanel · FontPickerSheet · ColorPickerSheet ✅
│   │   │   └── PositionGrid.kt                          ◐  PositionGridSheet.kt
│   │   ├── tools/ TimeShiftDialog · SyncToolPanel · AutoSplitDialog ·
│   │   │          AutoMergeDialog · SearchReplaceDialog    ✅
│   │   │   └── ValidationPanel.kt                       ◐  ValidationSheet.kt
│   │   └── export/ BurnInOptionsSheet                   ✅
│   │       └── SubtitleExportDialog.kt                  ◐  SubtitleExportSheet.kt
│   │
│   ├── feature-projects/                                ✅
│   └── feature-export/                                  ✅
│
├── ui/                                                  ✅  theme (3) + components (5)
│
└── docs/
    ├── architecture.md                                  ✅  (this file)
    ├── project-format.md                                ⛔
    ├── subtitle-format.md                               ⛔
    ├── roadmap.md                                       ⛔
    ├── banner.png                                       ➕ extra (README hero)
    └── app-icon.png                                     ➕ extra
```

## 2. Audit summary

| Metric | Value |
| --- | --- |
| Files requested by the spec | 166 |
| Present at the exact requested path | 146 |
| Content present under a merged/renamed file | 10 |
| Not written yet | 10 |

Not written yet:

1. `feature-editor/components/TimelinePanel.kt`
2. `feature-editor/components/LayerListPanel.kt`
3. `feature-editor/components/PropertiesPanel.kt`
4. `feature-editor/components/KeyframeEditor.kt`
5. `feature-editor/components/EffectBrowser.kt`
6. `feature-editor/components/MaskEditor.kt`
7. `docs/project-format.md`
8. `docs/subtitle-format.md`
9. `docs/roadmap.md`
10. `feature-editor` wiring: `EditorViewModel` / `EditorScreen` / `EditorRoute` still use the
    old single-screen state and must be switched to `EditorState` + `EditorIntent`.

## 3. Module dependency rules

```text
app ──▶ feature-* ──▶ ui
  │        │
  │        ├──▶ core-export ──▶ core-engine, core-media, core-subtitle, core-model
  │        ├──▶ core-storage ──▶ core-subtitle, core-model
  │        ├──▶ core-import  ──▶ core-subtitle, core-model
  │        └──▶ core-engine  ──▶ core-animation, core-media, core-model
  │
  └──▶ core-*  (no feature or ui dependency; no Compose plugin inside core/)
```

- `core/` modules are plain Android libraries — the Compose compiler plugin is applied only in
  `ui/` and `feature/` modules.
- `core-model` is the only place that defines serializable data; every module that touches layers
  depends on it.
- `core-subtitle` owns parsing, serialising, timecode, validation and editing operations; the
  subtitle UI never parses files itself.

## 4. Runtime flow

```text
SAF picker → core-import → core-subtitle (detect charset → parse) → core-model SubtitleTrack
   → core-storage (Room + sidecar .srt) → feature-subtitle editor → core-engine renderer
   → core-export (Media3 Transformer burn-in + sidecar) → share sheet
```

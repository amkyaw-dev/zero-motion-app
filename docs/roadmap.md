# Roadmap

## Shipped

### v0.1.0 — first APK
- 15-module Gradle build compiling end to end (JDK 17, AGP 8.5.2, SDK 35).
- Signed release APK published from GitHub Actions on `v*` tags.
- Subtitle engine complete: SRT / VTT / ASS parsing, serialising, timecode,
  charset detection, validation and the six editing operations.

### v0.2.0 — working editor
- `EditorState` + `EditorIntent` unidirectional state for the editor.
- Live preview: `PreviewCanvas` draws shapes, text, media placeholders with
  keyframed transforms, safe frame, subtitle burn-in overlay.
- `PreviewSurfaceView` opt-in GPU path (GL ES 3.0, `CompositionRenderer`).
- `TransformGizmo`: drag / pinch / rotate with automatic keyframe upsert.
- Panels: `TimelinePanel` (ruler, lanes, scrub, zoom), `LayerListPanel`,
  `PropertiesPanel` (transform, blend, text/shape props), `KeyframeEditor`
  (per-channel keys + easing cycle), `EffectBrowser`, `MaskEditor`.
- Layer CRUD: add (shape/text/image/video/null), duplicate, reorder, hide, delete.
- Project auto-seeded with a backdrop + title so the preview is never empty.
- Structure aligned 1:1 with the requested tree (model split into per-class
  files, subtitle sheets renamed, `UploadProgressState` extracted).

### v0.3.0 — media upload
- Toolbar → **Import image… / Import video…** opens the SAF picker
  (`rememberFilePickerLauncher`).
- `ImportManager` classifies the file, `AssetManager` copies it into app storage
  and indexes it in Room, then the editor creates a layer:
  - image → `ImageLayer` with decoded `sourceWidth/Height`
  - video → `VideoLayer` with `sourceWidth/Height`, fps and the real duration
    probed through `MediaMetadataRetriever`
- Layers are auto-scaled and centred to fit the composition.
- `EditorState.mediaPaths` maps `assetId → file`, so `PreviewCanvas` decodes real
  image bitmaps and video frames at the playhead (`VideoDecoder.decodeFrame`,
  bucketed to 100 ms).
- Progress bar while importing, plus messages for audio (unsupported) and
  subtitle files (redirect to the subtitle editor).

## Next

### v0.4.0 — export
- Wire `ExportScreen` to `ExportEngine` with progress, cancel and the share sheet.
- Timeline: drag layer bars to retime, trim handles, per-layer keyframe lanes.
- Undo / redo stack over `EditorIntent`.

### v0.5.0 — export polish
- Wire `ExportScreen` to `ExportEngine` with progress and share sheet.
- Subtitle burn-in preview parity with the editor overlay.
- Preset library (1080p / 720p / square / vertical).

### Later
- Keyframe curve editor, effect parameter UI per shader schema.
- Project templates and cloud sync.
- Tablet / foldable two-pane editor layout.

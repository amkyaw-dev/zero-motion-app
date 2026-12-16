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

## Next

### v0.3.0 — media
- Image and video import into layers (`core-import` → `core-media`), real texture
  binding in `PreviewSurfaceView`.
- Timeline: drag layer bars to retime, trim handles, per-layer keyframe lanes.
- Undo / redo stack over `EditorIntent`.

### v0.4.0 — export polish
- Wire `ExportScreen` to `ExportEngine` with progress and share sheet.
- Subtitle burn-in preview parity with the editor overlay.
- Preset library (1080p / 720p / square / vertical).

### Later
- Keyframe curve editor, effect parameter UI per shader schema.
- Project templates and cloud sync.
- Tablet / foldable two-pane editor layout.

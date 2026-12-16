# AGENTS.md

## Build

- Toolchain: JDK 17, Android SDK 35 (`build-tools;35.0.0`), AGP 8.5.2, Kotlin 2.0.20, Gradle wrapper 8.9.
- `./gradlew :app:assembleDebug` for the installable APK, `./gradlew :app:assembleRelease` for the unsigned release APK.
- Requires `JAVA_HOME` and `ANDROID_HOME`; the SDK licenses must be accepted (`sdkmanager --licenses`).

## Release

- Pushing a `v*` tag runs `.github/workflows/android.yml`, which builds the debug APK and attaches it to the GitHub release.
- Local signed releases: `zipalign -p 4` then `apksigner sign` with a keystore kept outside the repository (`*.jks` and `keystore.properties` are gitignored).

## Module conventions

- Modules under `core/` are plain Android/Kotlin libraries: do **not** apply the Compose compiler plugin there. Compose lives only in `ui/` and `feature/`.
- Core modules expose the model through `implementation(project(":core:core-model"))`; add it whenever a module references layer/property types.
- Model classes are `kotlinx.serialization`; any type reachable from a `@Serializable` class (for example `Easing`) must be `@Serializable` itself.
- Failures use `com.motion.core.common.Result` with `Result.ErrorCode`; the `getOrNull` / `map` helpers are extensions that need an explicit import.

## Structure record

- `PROJECT_STRUCTURE.md` holds the requested tree verbatim; all 166 requested
  files now exist at the requested paths.
- `docs/architecture.md` is the module/file audit, dependency rules and runtime flow.
- `feature-editor` is driven by `EditorState` + `EditorIntent` (see
  `EditorViewModel.onIntent`); new editor behaviour belongs there, not in composables.
- Docs: `docs/project-format.md` (JSON schema), `docs/subtitle-format.md`
  (SRT/VTT/ASS pipeline), `docs/roadmap.md` (milestones).

## Media pipeline

- Import: `EditorIntent.ImportMedia(uri)` → `ImportManager` → `AssetManager.import`
  (copies into `files/assets`, indexes in Room) → `ImageLayer`/`VideoLayer` with
  `assetId`; video metadata comes from `MediaMetadataRetriever`.
- Preview: `EditorState.mediaPaths` (assetId → path) feeds `PreviewCanvas`, which
  decodes images with `BitmapFactory` and video frames with `VideoDecoder`
  (100 ms buckets).
- Audio import is intentionally unsupported and reports a message.

## UI / layout rules (learned the hard way)

- **Never nest vertical scrolling.** `EditorScreen` owns the only
  `verticalScroll`; panels (`LayerListPanel`, `PropertiesPanel`, `KeyframeEditor`,
  `EffectBrowser`, `MaskEditor`) must stay plain `Column`s. A nested
  `verticalScroll`/`LazyColumn` is measured with infinite height and throws
  `IllegalStateException` at composition time — that was the v0.3.0 crash on
  opening a project.
- Use `Box(Modifier.weight(1f))` around `LazyColumn`s (cue list, pickers).
- Surface tokens: `SurfaceCard`, `SurfaceSunken`, `Hairline`, `AccentSoft`;
  flat surfaces + 1 dp hairlines, one accent (`Violet400`).

## Tests

`./gradlew :app:testDebugUnitTest` runs Robolectric + Compose smoke tests:
`LaunchTest` (activity launch), `EditorSmokeTest` (intent reducer + editor
composition), `ScreenSmokeTest` (projects / subtitle editor / export screens).
Add a screen here before shipping a new one — it catches layout crashes in CI.

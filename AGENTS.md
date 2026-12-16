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

- `PROJECT_STRUCTURE.md` holds the requested tree verbatim + mapping to the repo.
- `docs/architecture.md` is the canonical module/file tree, the structure audit
  (requested vs. present vs. missing) and the dependency rules. Update it whenever
  modules, files or dependencies change.
- Still missing at the time of writing: `feature-editor/components/{TimelinePanel,
  LayerListPanel, PropertiesPanel, KeyframeEditor, EffectBrowser, MaskEditor}.kt`,
  the `EditorViewModel`/`EditorScreen` rewiring to `EditorState` + `EditorIntent`,
  and `docs/{project-format,subtitle-format,roadmap}.md`.

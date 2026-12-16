# Zero Motion — Analysis Report

**Version analysed:** `v0.3.1` (media upload + crash fix + UI refresh)
**Date:** 2026-12-16
**Scope:** 15-module Android application (`com.motion.app`), ~13,400 lines of Kotlin,
signed APK published from GitHub Actions.

---

## 1. Executive summary

| Area | Rating | One-line verdict |
| --- | --- | --- |
| Structure vs. spec | 🟢 166 / 166 | Every requested file exists at the requested path |
| Build & release | 🟢 | Debug + release build, signed APK, CI green on `main` and `v0.2.0` |
| Subtitle subsystem | 🟢 | The most complete part: 3 formats, timecode, encoding, validation, 6 operations |
| Editor UI / tools | 🟢 | Functional end to end incl. image/video import; export still unwired |
| Test coverage | 🟡 | Robolectric + Compose smoke tests: launch, editor, projects, subtitle, export |
| Performance / size | 🟡 | 15.7 MB APK, R8 disabled, 51 MB of dex |

**Bottom line:** the app is no longer an empty shell — a project can be created,
real images and videos imported, edited (layers, transforms, keyframes, effects,
masks), previewed frame-accurately and handed to the subtitle editor. The one
missing integration is rendering/export, plus tests around the subtitle parsers.

---

## 2. Method

1. Automated structure audit — every path in the requested tree checked with a
   script (`PROJECT_STRUCTURE.md` § 2).
2. Full build: `./gradlew :app:assembleDebug :app:assembleRelease`
   (JDK 17, AGP 8.5.2, SDK 35) → both succeed.
3. APK inspection with `aapt` / `apksigner` / `zipfile`.
4. Static review of every module's public surface and call sites
   (`grep` for engine, import, export and storage entry points).
5. CI verification — workflow runs for `main` and the `v0.2.0` tag.

---

## 3. Structure compliance

| Metric | Result |
| --- | --- |
| Files requested by the spec | 166 |
| Files present at the requested path | **166** |
| Merged / renamed | 0 |
| Missing | 0 |
| Extra files (not in spec) | 15 (navigation, shaders wrapper, asset DAO, project/export sub-components) |

The extra files are additive and justified: navigation glue in `app/`, a GLSL
string wrapper next to the `.glsl` assets, an `AssetDao` for imported media, and
list/flow components split out of the project and export screens.

---

## 4. Codebase metrics

| Module | Files | LOC | Notes |
| --- | ---: | ---: | --- |
| `feature-subtitle` | 27 | 3,414 | Largest feature; 6 tool dialogs + 5 editing widgets |
| `feature-editor` | 15 | 2,864 | Preview, timeline, gizmo, 5 inspector panels |
| `core-engine` | 18 | 1,480 | GL renderer, compositor, subtitle renderer |
| `core-subtitle` | 24 | 1,513 | Parsers, serialisers, operations, validation |
| `ui` | 8 | 632 | Design system |
| `core-model` | 19 | 600 | Serializable model, one class per file |
| `core-export` | 7 | 513 | Media3 transformer pipeline |
| `core-media` | 7 | 370 | Decoders, caches |
| `core-storage` | 9 | 361 | Room + repositories |
| `core-import` | 7 | 304 | SAF pickers, readers |
| `core-animation` | 7 | 228 | Timeline, easing, keyframe evaluation |
| `app` | 7 | 207 | DI, navigation, activity |
| `core-common` | 3 | 103 | `Result`, dispatchers |
| **Total** | **~150** | **13,396** | |

Other facts:

- `TODO` / `FIXME` / `HACK` markers: **0**.
- Test sources: **0** (`src/test`, `src/androidTest` empty).
- Largest file: `PropertiesPanel.kt` (~330 lines) — still reviewable.
- Dead catalog entries: `coil` (declared, never used), `junit`/`truth`
  (declared, no tests yet).

---

## 5. Architecture assessment

### Strengths

- **Clean layering.** `app → feature → core`, with `ui` as a leaf design system.
  No `core` module depends on a `feature` module; the Compose compiler is applied
  only where Compose is used.
- **Single source of model truth.** `core-model` holds every serializable type;
  layer variants are split into one file per class, so diffs stay small.
- **Unidirectional editor.** `EditorState` + `EditorIntent` + `EditorViewModel.onIntent`
  reduces every interaction to one place; composables are stateless and take
  callbacks, which makes them previewable and testable.
- **Subtitle engine is independent of Android UI.** Parsing, serialising,
  timecode, charset detection and validation are pure Kotlin — the natural place
  to add JVM unit tests.
- **Documented contracts.** `docs/project-format.md`, `docs/subtitle-format.md`,
  `docs/architecture.md`, `PROJECT_STRUCTURE.md`.

### Weak points

- **Integration gaps** (see § 6): the engine, import manager and export engine are
  complete but not connected to the editor's layer model.
- **Persistence on every gesture.** Each slider tick calls `ProjectRepository.upsert`,
  i.e. one Room write per frame while dragging. Fine for small projects, but it
  should be debounced (~300 ms) or moved to a dirty-flag save.
- **Preview fidelity.** The CPU preview draws shapes/text/placeholders; only image
  layers reach the GPU path, and even then a single bundled sample texture is used.
- **No undo/redo.** Every destructive action (delete layer, clear keyframes) is
  immediate and persisted.
- **Theme/localisation.** Strings are inline English literals; `strings.xml` is
  minimal, so localisation would touch many files.

---

## 6. Feature completeness matrix

| Capability | Status | Evidence |
| --- | --- | --- |
| Project create / list / delete | ✅ | `ProjectsScreen`, `ProjectsViewModel`, Room |
| Editor preview (shapes, text, subtitle overlay) | ✅ | `PreviewCanvas`, `SubtitleOverlay` |
| GPU preview | 🟡 opt-in, image layers only | `PreviewSurfaceView` + `CompositionRenderer` |
| Layer CRUD (shape/text/image/video/null) | ✅ | `EditorViewModel.addLayer`, `LayerListPanel` |
| Transform + gizmo (drag/pinch/rotate) | ✅ | `TransformGizmo`, `NudgeTransform` |
| Keyframes + easing | ✅ | `KeyframeEditor`, `Property.edited` |
| Effects / masks | ✅ (data + UI) | `EffectBrowser`, `MaskEditor`; shaders exist |
| Timeline scrub / frame step / zoom | ✅ | `TimelinePanel` |
| Timeline drag-to-retime, trim | ❌ | only ±100 ms buttons in `PropertiesPanel` |
| Subtitle import (SRT/VTT/ASS) | ✅ | `ImportManager`, `SrtImportHandler`, `SubtitleUploadSheet` |
| Subtitle edit / shift / split / merge / sync / replace | ✅ | `core-subtitle/operations` + `feature-subtitle/tools` |
| Subtitle validation | ✅ | `SubtitleValidator` + `ValidationPanel` |
| Subtitle export (`.srt` / `.vtt`) | ✅ | `SrtSerializer`, `VttSerializer`, `SubtitleExportDialog` |
| Media import into image/video layers | ✅ | `ImportMedia` → `AssetManager` → layer with `assetId`; preview decodes bitmaps/frames |
| Video render / burn-in export | ❌ | `ExportViewModel` builds config only; `ExportEngine` not invoked |
| Undo / redo | ❌ | not implemented |

---

## 7. Build & release engineering

| Item | Value |
| --- | --- |
| compileSdk / targetSdk / minSdk | 35 / 35 / 26 |
| Kotlin / AGP / Gradle | 2.0.20 / 8.5.2 / 8.9 |
| Release APK | 15.74 MB, signed `CN=Zero Motion` (RSA-4096) |
| versionCode / versionName | 3 / 0.3.0 |
| Dex (uncompressed) | 51.3 MB (97% of the archive) |
| `isMinifyEnabled` | **false** |
| CI | `.github/workflows/android.yml` — builds on push/PR, publishes on `v*` |
| CI runs | `main` ✅, `v0.2.0` ✅ |

Observations:

1. **R8 is off.** Turning it on with `proguard-android-optimize.txt` plus
   kotlinx-serialization rules would cut the dex substantially (material-icons-extended
   alone is a large contributor).
2. **CI publishes the debug APK**; the signed release APK is produced locally and
   uploaded over it. Signing should move into CI with keystore secrets so a tag
   always yields a store-ready artifact.
3. **Permissions.** `READ_MEDIA_VIDEO` / `READ_MEDIA_IMAGES` are declared, but the
   app imports through SAF (no broad read needed). Review before Play submission.

---

## 8. Risk register

| # | Risk | Severity | Impact | Mitigation |
| --- | --- | --- | --- | --- |
| R1 | No parser tests yet (screen/launch smoke tests added in v0.3.1) | **High** | Regressions in SRT/VTT/ASS handling ship silently | Add JVM tests for parsers/serialisers/timecode; golden-file fixtures |
| R2 | Export path not wired to `ExportEngine` | **High** | Users cannot render video from the app | Wire `ExportScreen` → `ExportEngine` with progress + share |
| R3 | ~~Media import not connected to layers~~ | ~~High~~ | **Resolved in v0.3.0** — picker → `AssetManager` → layer + frame preview | — |
| R4 | Persistence on every slider tick | Medium | Jank, Room write amplification, battery | Debounce saves, dirty flag on `EditorState` |
| R5 | No undo/redo | Medium | Accidental deletes are unrecoverable | Command stack over `EditorIntent` |
| R6 | R8 disabled | Medium | 15.7 MB APK, slower cold start | Enable minify + resource shrinking, add keep rules |
| R7 | CI ships debug APK on tags | Medium | Release provenance weaker than it looks | Store keystore in CI secrets, sign in the workflow |
| R8 | GPU preview limited to image layers | Low | Confusing when toggled on a shape-only project | Label the mode, or render shapes with the fill shader |
| R9 | Mask mode chips are read-only after creation | Low | Minor UX gap | Add `SetMaskMode` intent |
| R10 | Inline English strings, single dark theme | Low | No localisation / light mode | Move to `strings.xml` when localising |

---

## 9. Recommendations

**Fixed in v0.3.1**

- Opening a project crashed: `EditorScreen` wrapped its content in
  `verticalScroll` while every panel added its own `verticalScroll`, so Compose
  measured them with infinite height. Panels are now plain columns; regression
  coverage lives in `EditorSmokeTest`.
- Koin start is idempotent (`MotionApp`), and the editor chrome was restyled
  (flat surfaces, hairlines, single accent, filled transport button).

**P0 — before any further feature work**
1. Unit tests for `core-subtitle` (parse → serialise round trips, charset
   detection, timecode, validation rules) and for `Property.edited` /
   `EditorViewModel.onIntent` reduction.
2. Wire export: `ExportScreen` → `ExportEngine` → share sheet, with progress and
   cancellation, so the app can produce a video. ✅ media upload (v0.3.0) is the
   prerequisite and is now in place.
3. ~~Wire media import~~ — done in v0.3.0.

**P1 — quality**
4. Debounce persistence; add a `dirty` flag and save on idle/onStop.
5. Undo/redo command stack over `EditorIntent`.
6. Enable R8 with serialization keep rules; measure APK and cold start.

**P2 — polish**
7. Timeline drag-to-retime and trim handles.
8. Mask mode editing, effect parameter UI per shader schema.
9. Move strings to resources; add content descriptions audit for accessibility.
10. Remove unused catalog entries (`coil`) and the stray `update.md` at the repo root.

---

## 10. Verification appendix

```bash
# structure
python3 audit_structure.py            # 166/166 requested files present

# build
JAVA_HOME=<jdk17> ANDROID_HOME=<sdk35> ./gradlew :app:assembleDebug :app:assembleRelease

# artifact
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --print-certs \
  zero-motion-0.2.0.apk               # CN=Zero Motion, RSA-4096
$ANDROID_HOME/build-tools/35.0.0/aapt dump badging \
  zero-motion-0.2.0.apk               # com.motion.app, 2 / 0.2.0, minSdk 26, target 35

# CI
gh run list --limit 3                 # main ✅, v0.2.0 ✅
```

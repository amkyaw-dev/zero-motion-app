# Zero Motion

**A modular Android motion-design editor with a subtitle system as its centerpiece.**

Import, edit, time, style, validate and export captions (`.srt`, `.vtt`, `.ass`) — or burn them into a rendered video.

<br/>

![Banner](docs/banner.png)

<br/>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09.03-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)](#)
[![Gradle](https://img.shields.io/badge/Gradle-8.x%20%2B%20AGP%208.5.2-02303A?logo=gradle&logoColor=white)](#)
[![License](https://img.shields.io/badge/License-Boost%201.0-orange)](LICENSE)
[![Status](https://img.shields.io/badge/status-scaffold%20%C2%B7%20static--checked-yellow)](#status)

<br/>

[**Download the latest APK →**](https://github.com/amkyaw-dev/zero-motion-app/releases/latest)

<br/>

## Table of contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Subtitle pipeline](#subtitle-pipeline)
- [Module map](#module-map)
- [Tech stack](#tech-stack)
- [Project layout](#project-layout)
- [Design system](#design-system)
- [Getting started](#getting-started)
- [Status](#status)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

<br/>

## Overview

Zero Motion is a modular, offline-first Android app for editing motion compositions and their subtitles on a phone. It is built in a feature/core multi-module layout so the rendering engine, animation system, media pipeline and subtitle tooling can evolve independently.

The subtitle workflow gets first-class treatment: SAF import with charset detection, a cue-by-cue editor with ±10 ms / ±100 ms nudges, style controls (font, fill, outline, shadow, 9-point anchor), batch tools (time shift, sync, auto-split, auto-merge, search & replace), validation, sidecar export and burn-in export.

<br/>

## Features

| Area | What's included |
| --- | --- |
| **Subtitles** | SRT / WebVTT / ASS parsing & serialization, charset detection (UTF-8 / UTF-16 / ANSI), BOM stripping, timecode + FPS conversion, validation (overlap, gap, duration), cue CRUD |
| **Subtitle tools** | Global time shift, sync to markers, auto-split long lines, auto-merge short cues, search & replace, issue panel |
| **Subtitle editor** | Cue list, text & timing editors, timeline ruler, keyboard shortcuts, style sheet, font/color pickers, 9-point position grid, encoding confirmation, export sheet |
| **Import** | Storage Access Framework picker, document reader, URI metadata (name / size / MIME), SRT + media import handlers |
| **Rendering** | OpenGL ES render graph, layer compositor, masks, GL shaders for compositing / blur / color adjust / glow / subtitle outline, subtitle texture cache & layout engine |
| **Animation** | Timeline, animation tracks, keyframe evaluation, linear & cubic-bezier easing with presets |
| **Media** | Image / video / audio decoders, text renderer, font manager, texture & frame caches |
| **Export** | Video & audio encoders, muxer, configurable resolution / FPS / bitrate, subtitle burn-in and sidecar export |
| **Storage** | Room database (projects, subtitles, assets), repositories, project serializer, subtitle asset store |
| **Design system** | Dark motion-studio theme with violet → cyan accents, reusable buttons, sliders, timecode & wheel pickers |

<br/>

## Architecture

An engineering analysis of the current build (structure, metrics, risks, roadmap)
lives in [`docs/analysis-report.md`](docs/analysis-report.md).

The requested structure is stored verbatim in
[`PROJECT_STRUCTURE.md`](PROJECT_STRUCTURE.md); the per-file audit and dependency
rules live in [`docs/architecture.md`](docs/architecture.md).

```mermaid
flowchart TB
    APP[":app<br/>MotionApp · Koin DI · MainActivity · NavHost"]

    subgraph FEATURES[":feature"]
        direction LR
        F1["feature-projects"]
        F2["feature-editor"]
        F3["feature-subtitle"]
        F4["feature-export"]
    end

    subgraph CORES[":core"]
        direction LR
        C0["core-common"]
        C1["core-model"]
        C2["core-animation"]
        C3["core-media"]
        C4["core-engine"]
        C5["core-subtitle"]
        C6["core-import"]
        C7["core-export"]
        C8["core-storage"]
    end

    UI[":ui — design system"]

    APP --> FEATURES
    APP --> UI
    FEATURES --> CORES
    FEATURES --> UI

    C4 --> C2 & C3 & C1 & C5
    C6 --> C5 & C1
    C7 --> C4 & C5 & C1
    C8 --> C1 & C5
```

Rules of the layout:

- **`:core`** modules never depend on `:feature` or `:app`.
- **`:feature`** modules depend on `:core` + `:ui`, never on each other.
- **`:app`** is the only module that wires navigation and dependency injection.
- **`:ui`** holds the design system and has no business logic.

<br/>

## Subtitle pipeline

```mermaid
flowchart LR
    A["SAF picker"] --> B["CharsetDetector<br/>+ BomStripper"]
    B --> C{"ParserRegistry"}
    C -->|".srt"| D["SrtParser"]
    C -->|".vtt"| E["VttParser"]
    C -->|".ass / .ssa"| F["AssParser"]
    D & E & F --> G["SubtitleTrack"]
    G --> H["SubtitleEditor<br/>operations"]
    H --> I["SubtitleValidator"]
    G --> J["SubtitleRenderer<br/>texture + quad"]
    J --> K["SubtitleBurnInExporter"]
    G --> L["SubtitleSidecarExporter<br/>.srt / .vtt"]
```

| Stage | Package | Responsibility |
| --- | --- | --- |
| Parse | `core-subtitle/parser` | Format detection and tolerant parsing into `SubtitleCue` |
| Serialize | `core-subtitle/serializer` | Round-trip `.srt` and `.vtt` output |
| Timecode | `core-subtitle/timecode` | `HH:MM:SS,mmm` ↔ milliseconds, frame-based conversion |
| Encoding | `core-subtitle/encoding` | Charset detection and BOM handling |
| Validate | `core-subtitle/validation` | Overlaps, short cues, gaps and timing sanity |
| Edit | `core-subtitle/operations` | Shift, sync, split, merge, search & replace |
| Render | `core-engine/subtitle` | Wrap, anchor and box layout → cached GL texture |
| Export | `core-export/subtitle` | Burn-in overlay or sidecar file |

<br/>

## Module map

| Module | Type | Purpose |
| --- | --- | --- |
| `:app` | Application | `MotionApp`, `MainActivity`, Koin module, navigation routes |
| `:feature:feature-projects` | Feature | Projects grid, project creation, subtitle/editor entry points |
| `:feature:feature-editor` | Feature | Composition editor screen, preview stage, timeline summary |
| `:feature:feature-subtitle` | Feature | Complete subtitle editor UI and ViewModel |
| `:feature:feature-export` | Feature | Export options, progress, result sheet |
| `:core:core-common` | Core | Dispatchers, `Result`, float extensions |
| `:core:core-model` | Core | `Project`, `Composition`, layers, keyframes, `SubtitleTrack` / `Cue` / `Style` / `Format` |
| `:core:core-engine` | Core | `CompositionRenderer`, `RenderGraph`, GL wrappers, shaders, compositor |
| `:core:core-animation` | Core | `Timeline`, `AnimationTrack`, `KeyframeEvaluator`, easing |
| `:core:core-media` | Core | Image / video / audio decoding, `TextRenderer`, caches |
| `:core:core-subtitle` | Core | Parsers, serializers, timecode, encoding, validation, editing operations |
| `:core:core-import` | Core | SAF picker launchers, document reader, import handlers |
| `:core:core-export` | Core | Encoding, muxing, burn-in and sidecar subtitle export |
| `:core:core-storage` | Core | Room database, DAOs, repositories, asset & subtitle stores |
| `:ui` | Design system | Theme, typography, colors, shared components |

<br/>

## Tech stack

| Layer | Choice |
| --- | --- |
| Language | Kotlin 2.0.20 (official code style) |
| UI | Jetpack Compose (BOM 2024.09.03) + Material 3 |
| Navigation | Navigation Compose 2.8.1 |
| DI | Koin 4.0.0 |
| Persistence | Room 2.6.1 + kotlinx.serialization 1.7.3 |
| Async | Kotlin Coroutines 1.9.0 |
| Images / video | Coil 2.7.0, Media3 1.4.1 |
| Graphics | OpenGL ES 2.0 (GLSL shaders) |
| Build | Gradle 8.x, Android Gradle Plugin 8.5.2, version catalog |
| SDK | `compileSdk` / `targetSdk` 35, `minSdk` 26 (Android 8.0) |
| Java | 17 |

<br/>

## Project layout

```text
zero-motion-app/
├── settings.gradle.kts          # 15 Gradle modules
├── build.gradle.kts
├── gradle/libs.versions.toml    # version catalog
├── app/                         # application shell + launcher icon
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/motion/app/ # MotionApp, MainActivity, di/, navigation/
│       └── res/                 # adaptive + legacy launcher icon, themes
├── core/
│   ├── core-model/              # project/composition/layer/subtitle models
│   ├── core-engine/             # GL renderer, compositor, shaders, subtitle renderer
│   ├── core-animation/          # timeline, keyframes, easing
│   ├── core-media/              # decoders, text rendering, caches
│   ├── core-subtitle/           # parsers, serializers, timecode, validation, operations
│   ├── core-import/             # SAF pickers, document readers, import handlers
│   ├── core-export/             # encoders, muxer, subtitle burn-in / sidecar
│   ├── core-storage/            # Room database, repositories
│   └── core-common/             # Result, dispatchers, extensions
├── feature/
│   ├── feature-projects/
│   ├── feature-editor/
│   ├── feature-subtitle/        # list/, editing/, style/, tools/, upload/, export/
│   └── feature-export/
├── ui/                          # color, type, theme, components
└── docs/                        # architecture, format specs, roadmap, banner/icon
```

<br/>

## Design system

The UI uses a dark "motion studio" palette defined in `ui/theme/Color.kt`:

| Token | Value | Role |
| --- | --- | --- |
| `Black900` | `#0B0C10` | App background |
| `Ink850` / `Ink800` / `Ink700` | `#12131A` / `#171923` / `#1E2130` | Surfaces, cards, controls |
| `Violet500` / `Violet400` | `#7C5CFF` / `#9784FF` | Primary accent |
| `Cyan400` | `#3FE0C5` | Secondary accent / highlights |
| `TextHigh` / `TextMid` / `TextLow` | `#F2F3F7` / `#A6A9BC` / `#6A6E83` | Type hierarchy |
| `Success` / `Warning` / `Danger` | `#4ADE80` / `#FFC857` / `#FF5C72` | Semantic states |

Shared components: `MotionButton`, `MotionIcon`, `MotionSlider`, `TimecodePicker` (`HH:MM:SS,mmm`), `WheelPicker`.

<br/>

## Getting started

### Requirements

- JDK 17
- Android SDK Platform 35 and build-tools
- Android Studio Ladybug or newer (optional)

### Clone and build

```bash
git clone https://github.com/amkyaw-dev/zero-motion-app.git
cd zero-motion-app
./gradlew :app:assembleDebug
```

Install the debug build on a connected device or emulator:

```bash
./gradlew :app:installDebug
```

Both `assembleDebug` and `assembleRelease` build cleanly with JDK 17 and
Android SDK 35. Release builds are unsigned; sign them with your own keystore
before distribution.

<br/>

## Status

| Item | State |
| --- | --- |
| Gradle module layout | Done |
| Core models, subtitle engine, import/export/storage | Done |
| Compose design system + app shell (DI, navigation) | Done |
| Projects, editor, subtitle editor, export screens | Done |
| Launcher icon (adaptive + legacy, 5 densities) | Done |
| Gradle compilation (`:app:assembleDebug` / `assembleRelease`) | Passing (AGP 8.5.2, JDK 17, SDK 35) |
| Instrumentation / UI tests | Not written yet |

<br/>

## Roadmap

- [x] First clean `:app:assembleDebug` build
- [ ] Wire composition preview to `CompositionRenderer` (GL surface)
- [ ] Real-time subtitle preview overlay from `SubtitleRenderer`
- [ ] Timeline panel with layer/keyframe editing
- [ ] Export pipeline end-to-end (render → encode → burn-in → mux)
- [ ] Unit tests for parsers, timecode and operations
- [ ] Project backup / import for `.motion` project files

<br/>

## Contributing

1. Fork the repository and create a topic branch (`git checkout -b feature/name`).
2. Keep modules dependency-clean (`:core` never imports `:feature`).
3. Follow the existing Kotlin style and Compose conventions.
4. Add tests for subtitle parsing, timecode and editing operations.
5. Open a pull request describing the change and how it was verified.

<br/>

## License

Released under the [Boost Software License 1.0](LICENSE).

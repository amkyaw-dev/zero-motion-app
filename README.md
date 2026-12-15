# Zero Motion

Android motion-design editor built with Kotlin, Jetpack Compose and a modular
multi-module Gradle setup. The subtitle system (SRT / WebVTT / ASS) is the
centerpiece: import, edit, style, validate, sync and export captions from a
purpose-built editor flow.

![Zero Motion app icon](docs/app-icon.png)

## Modules

| Module | Purpose |
| --- | --- |
| `:app` | Application shell, Koin DI, navigation, launcher icon |
| `:core:core-model` | Project, Composition, layers, keyframes, subtitle track/cue/style/format |
| `:core:core-engine` | OpenGL render graph, compositor, subtitle renderer and shaders |
| `:core:core-animation` | Timeline, tracks, keyframe evaluation, easing |
| `:core:core-media` | Image/video/audio decoding, text rendering, texture/frame caches |
| `:core:core-subtitle` | Parsers (SRT/VTT/ASS), serializers, timecode, encoding, validation, editing operations |
| `:core:core-import` | SAF pickers, document reading, SRT and media import handlers |
| `:core:core-export` | Video/audio encoding, muxing, subtitle burn-in and sidecar export |
| `:core:core-storage` | Room database, repositories, project serializer, subtitle asset store |
| `:feature:feature-projects` | Projects grid and creation flow |
| `:feature:feature-editor` | Composition editor screen and timeline summary |
| `:feature:feature-subtitle` | Full subtitle editor: cue list, timing, style, tools, upload, export |
| `:feature:feature-export` | Export configuration and progress UI |
| `:ui` | Design system: color, type, theme, buttons, sliders, timecode picker |

## Subtitle workflow

1. **Upload** — pick `.srt`, `.vtt` or `.ass` through SAF; charset is detected and confirmed.
2. **Edit** — cue list, text editor, in/out timecode picker, nudge buttons (±10 ms / ±100 ms), keyboard shortcuts.
3. **Style** — font, size, color, outline, shadow, 9-point anchor and box layout.
4. **Tools** — global time shift, sync to markers, auto-split, auto-merge, search & replace, validation.
5. **Export** — `.srt` / `.vtt` sidecar or burned-in subtitles in the exported MP4.

## Build

Requires JDK 17 and Android SDK 35. Gradle wrapper files are generated on first
`gradle wrapper` run; the project was scaffolded in an environment without a
JDK/Android SDK, so static validation only has been performed here.

```bash
gradle :app:assembleDebug
```

## App icon

The launcher icon is a violet gradient tile with a white disc holding a
purple microphone and white waveform — generated as adaptive icon layers
(`ic_launcher_background` / `ic_launcher_foreground`) plus legacy mipmaps for
every density. A 512 px preview is at `docs/app-icon.png`.

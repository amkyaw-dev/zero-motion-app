# Subtitle system

The subtitle pipeline is the centrepiece of Zero Motion: it lives entirely in
`core-subtitle` and is consumed by `feature-subtitle` (editing) and
`core-export` (burn-in / sidecar).

## Supported formats

| Format | Read | Write | Notes |
| --- | --- | --- | --- |
| SubRip (`.srt`) | ✅ `SrtParser` | ✅ `SrtSerializer` | `HH:MM:SS,mmm` timecodes, optional numeric index |
| WebVTT (`.vtt`) | ✅ `VttParser` | ✅ `VttSerializer` | `.` millisecond separator, `WEBVTT` header, `<v>` voice tags kept in `cue.tag` |
| ASS/SSA (`.ass`, `.ssa`) | ✅ `AssParser` | — | Reads `[Events]` dialogue lines, `{\an8}` style anchors, `\N` line breaks |

`ParserRegistry` resolves a parser from the file extension or MIME type;
`ParserException` carries the failing line so the UI can point at it.

## Model

```text
SubtitleTrack(id, name, enabled, style, format, cues)
  └── SubtitleCue(id, startMs, endMs, lines[], styleOverride, tag)
        └── CueStyleOverride(italic, bold, underline, color, position)
SubtitleStyle(fontFamily, fontSize, fontWeight, fillColor, outlineColor,
              outlineWidth, shadowColor, shadowBlur, shadowOffsetX/Y,
              backgroundEnabled, backgroundColor, anchor, marginBottomPx,
              lineSpacing, …)
```

- Colours are ARGB stored as `Long`.
- `SubtitleAnchor` is the 3×3 grid used by the position picker.
- A cue is visible when `startMs <= t <= endMs` (`SubtitleTrack.cueAt`).

## Timecode

`TimecodeFormatter` / `TimecodeParser` convert between `"00:00:01,500"` and
milliseconds; `FpsTimecodeConverter` maps frames ↔ ms for frame-accurate nudge
(±10 ms / ±100 ms in the editor, one frame on the timeline).

## Encoding

Uploaded files are not trusted to be UTF-8:

1. `BomStripper` removes UTF-8 / UTF-16 BOMs.
2. `CharsetDetector` guesses UTF-8, UTF-16LE/BE, or a single-byte ANSI fallback.
3. When detection is ambiguous the editor shows `EncodingConfirmDialog` so the
   user can pick before parsing.

## Validation

`SubtitleValidator` reports `ValidationIssue`s:

| Code | Meaning |
| --- | --- |
| `Overlap` | Two cues share time |
| `NegativeDuration` | `endMs < startMs` |
| `TooShort` | Cue shorter than the readability floor (~700 ms) |
| `TooLong` | Cue longer than ~7 s |
| `TooManyLines` | More than 2–3 lines |
| `LineTooLong` | Line wider than ~42 characters |
| `Gap` | Suspicious gap between adjacent cues |

Issues are surfaced in `tools/ValidationPanel.kt` and never block export.

## Operations (`core-subtitle/operations`)

| Operation | Effect |
| --- | --- |
| `SubtitleEditor` | Add / remove / edit a cue, re-sorts by start time |
| `TimeShiftOperation` | Adds an offset to every cue, clamped at 0 |
| `AutoSplitOperation` | Splits an over-long cue at the best sentence boundary |
| `AutoMergeOperation` | Merges short neighbouring cues |
| `SyncOperation` | Aligns cues to audio markers / a reference track |
| `SearchReplaceOperation` | Regex-aware find & replace across cues |

## Editor UX (`feature-subtitle`)

- `upload/SubtitleUploadSheet` → SAF picker → parse → `EncodingConfirmDialog` when needed.
- `list/CueListPanel` shows cues with filters; `editing/*` handles text, timing,
  a visual ruler and nudge buttons.
- `style/*` edits the shared track style; `tools/*` hosts shift, sync, split,
  merge, search-replace and validation.
- `export/*` writes `.srt`/`.vtt` or hands burn-in options to `core-export`.

## Export

- `SubtitleSidecarExporter` writes a `.srt` next to the rendered video.
- `SubtitleBurnInExporter` rasterises cues through `SubtitleRenderer`
  (`core-engine`, `subtitle_outline.glsl` for outline + shadow) and composites
  them into the Media3 `Transformer` pipeline.

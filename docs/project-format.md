# Project format

Zero Motion stores a project as one JSON document serialised with
`kotlinx.serialization` (`core-storage/ProjectSerializer.kt`) and mirrored into
Room for listing (`ProjectEntity`).

## Top level

```json
{
  "id": "proj-1734300000000",
  "name": "Untitled project",
  "createdAt": 1734300000000,
  "updatedAt": 1734300005000,
  "version": 1,
  "activeCompositionId": "comp-1734300000000",
  "compositions": [ /* Composition[] */ ]
}
```

| Field | Type | Notes |
| --- | --- | --- |
| `id` | string | Stable identifier, `proj-<timestamp>` for new projects |
| `version` | int | Bumped on breaking schema changes; readers must reject unknown majors |
| `activeCompositionId` | string | Falls back to the first composition when missing |
| `compositions` | array | One or more compositions; only one is edited at a time |

## Composition

```json
{
  "id": "comp-1734300000000",
  "name": "Main",
  "width": 1920,
  "height": 1080,
  "fps": 30.0,
  "durationMs": 10000,
  "backgroundColor": 4278190080,
  "layers": [ /* Layer[] */ ],
  "subtitleTrack": { /* SubtitleTrack */ }
}
```

Layers are painted in array order — **last layer is topmost**.

## Layer

`Layer` is a sealed class. Every variant shares:

| Field | Type | Meaning |
| --- | --- | --- |
| `id` | string | `img-…`, `txt-…`, `shp-…`, `vid-…`, `nul-…` |
| `name` | string | Display name |
| `startTimeMs` / `durationMs` | long | Visibility window on the timeline |
| `transform` | Transform | Position, anchor, scale, rotation, opacity |
| `blendMode` | enum | `Normal`, `Multiply`, `Screen`, … (18 modes) |
| `masks` | array | Vector masks |
| `effects` | array | Effect stack, applied in order |
| `enabled` | bool | Hidden layers stay in the file |
| `parentId` | string | Parenting for null-object rigs |

Variants add their own fields:

| Variant | Extra fields |
| --- | --- |
| `ImageLayer` | `assetId`, `sourceWidth`, `sourceHeight` |
| `VideoLayer` | `assetId`, `sourceWidth`, `sourceHeight`, `fps`, `volume`, `loop` |
| `TextLayer` | `text`, `fontSize`, `fillColor`, `strokeColor`, `strokeWidth`, `fontWeight`, `letterSpacing`, `lineHeight`, `textAlign` |
| `ShapeLayer` | `shape` (`Rectangle`/`Ellipse`/`Triangle`/`Star`/`Hexagon`/`Line`), `width`, `height`, `radius`, `fillColor`, `strokeColor`, `strokeWidth` |
| `NullLayer` | — (transform-only controller) |

## Transform and animated properties

```json
{
  "positionX": { "value": 960.0, "keyframes": [] },
  "scaleX": { "value": 1.0, "keyframes": [
    { "timeMs": 0, "value": 1.0, "easing": { "x1": 0.42, "y1": 0.0, "x2": 1.0, "y2": 1.0 }, "hold": false }
  ] }
}
```

- `Property.value` is used when `keyframes` is empty.
- With keyframes, the value is interpolated between neighbours with each key's
  outgoing `easing`; `hold: true` keeps the value until the next key.
- Editing a value while a property is animated **upserts a keyframe at the playhead**
  (`Property.edited`), which is why dragging on the canvas records motion.

`Easing` presets: `Linear`, `EaseIn`, `EaseOut`, `EaseInOut`, or an explicit cubic
bezier `(x1, y1, x2, y2)`.

## Effects

```json
{ "id": "fx-1a2b3c4d", "name": "Blur", "type": "Blur", "enabled": true,
  "parameters": { "radius": 12.0 }, "intensity": 1.0 }
```

`type` is one of `DropShadow`, `Glow`, `Blur`, `ColorAdjust`,
`ChromaticAberration`, `Vignette`, `Grain`, `Fill`, `SubtitleOutline`.
Parameters are free-form floats keyed by the shader's schema; unknown keys are
ignored by older builds.

## Masks

```json
{ "id": "mask-1a2b3c4d", "name": "Mask 1", "mode": "Add",
  "points": [ { "x": 0.2, "y": 0.2, "inTangentX": 0, "inTangentY": 0,
                "outTangentX": 0, "outTangentY": 0 } ],
  "opacity": { "value": 1.0 }, "inverted": false, "feather": 8.0 }
```

Points are normalised to `0..1` of the layer bounds, so masks survive resolution
changes. `mode` is `Add`, `Subtract`, `Intersect` or `Difference`.

## On-disk layout

```text
files/
├── zero-motion.db          # Room: projects, assets, subtitles
└── assets/                 # copied media, named "<timestamp>-<safe name>"
    └── 1734300000000-clip.mp4
subtitles/<projectId>/      # sidecar .srt files written by SubtitleAssetStore
```

Imported media is copied into app-private storage at import time because SAF
grants are revocable.

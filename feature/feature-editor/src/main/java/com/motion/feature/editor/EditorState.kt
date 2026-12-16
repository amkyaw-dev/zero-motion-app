package com.motion.feature.editor

import com.motion.core.model.Composition
import com.motion.core.model.Layer
import com.motion.core.model.Project
import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleStyle

/** Inspector tabs shown under the preview. */
enum class EditorPanel(val label: String) {
    Layers("Layers"),
    Properties("Props"),
    Keyframes("Keys"),
    Effects("FX"),
    Masks("Masks"),
}

/** Transform channels that can be edited and keyframed. */
enum class AnimatableProperty(val label: String, val isPercent: Boolean = false) {
    PositionX("Position X"),
    PositionY("Position Y"),
    ScaleX("Scale X", isPercent = true),
    ScaleY("Scale Y", isPercent = true),
    Rotation("Rotation"),
    Opacity("Opacity", isPercent = true),
    AnchorX("Anchor X"),
    AnchorY("Anchor Y"),
}

/**
 * Single source of truth for the editor screen: the loaded project plus the
 * transient editing state (selection, playhead, active inspector tab).
 */
data class EditorState(
    val projectId: String = "",
    val project: Project? = null,
    val loading: Boolean = true,
    val selectedLayerId: String? = null,
    val playheadMs: Long = 0L,
    val isPlaying: Boolean = false,
    val panel: EditorPanel = EditorPanel.Layers,
    val selectedProperty: AnimatableProperty = AnimatableProperty.PositionX,
    val timelineZoom: Float = 1f,
    val showSafeFrame: Boolean = true,
    val useGpuPreview: Boolean = false,
    val message: String? = null,
    val importing: Boolean = false,
    /** assetId -> absolute file path, so the preview can decode frames. */
    val mediaPaths: Map<String, String> = emptyMap(),
) {
    val composition: Composition? get() = project?.activeComposition

    val layers: List<Layer> get() = composition?.layers.orEmpty()

    val selectedLayer: Layer? get() = layers.firstOrNull { it.id == selectedLayerId }

    val durationMs: Long get() = (composition?.durationMs ?: 0L).coerceAtLeast(1L)

    val subtitleTrack get() = composition?.subtitleTrack

    val activeCue: SubtitleCue? get() = subtitleTrack?.takeIf { it.enabled }?.cueAt(playheadMs)

    val subtitleStyle: SubtitleStyle? get() = subtitleTrack?.style

    /** Frame-stepping uses the composition rate, clamped to sane values. */
    val frameMs: Long get() = (1000f / (composition?.fps ?: 30f)).toLong().coerceAtLeast(1L)
}

/** `HH:MM:SS.mmm` used by the preview badge and the timeline ruler. */
fun formatTimecode(timeMs: Long): String {
    val clamped = timeMs.coerceAtLeast(0L)
    val hours = clamped / 3_600_000
    val minutes = (clamped / 60_000) % 60
    val seconds = (clamped / 1_000) % 60
    val millis = clamped % 1_000
    return "%02d:%02d:%02d.%03d".format(hours, minutes, seconds, millis)
}

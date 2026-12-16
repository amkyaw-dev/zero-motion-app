package com.motion.feature.editor

import android.net.Uri
import com.motion.core.model.BlendMode
import com.motion.core.model.Easing
import com.motion.core.model.EffectType
import com.motion.core.model.LayerType
import com.motion.core.model.MaskMode
import com.motion.core.model.ShapeType

/** Everything the editor UI can ask the view model to do. */
sealed interface EditorIntent {

    data class SelectLayer(val layerId: String?) : EditorIntent

    data class Seek(val timeMs: Long) : EditorIntent

    data class StepFrames(val frames: Int) : EditorIntent

    data object TogglePlayback : EditorIntent

    data class SetZoom(val zoom: Float) : EditorIntent

    data class SelectPanel(val panel: EditorPanel) : EditorIntent

    data class SelectProperty(val property: AnimatableProperty) : EditorIntent

    data object ToggleSafeFrame : EditorIntent

    data object ToggleGpuPreview : EditorIntent

    data class AddLayer(val type: LayerType) : EditorIntent

    /** Picked image / video from the SAF picker; the mime type decides the layer. */
    data class ImportMedia(val uri: Uri) : EditorIntent

    data class DeleteLayer(val layerId: String) : EditorIntent

    data class DuplicateLayer(val layerId: String) : EditorIntent

    data class RenameLayer(val layerId: String, val name: String) : EditorIntent

    /** Positive moves the layer up in the stack, negative moves it down. */
    data class MoveLayer(val layerId: String, val direction: Int) : EditorIntent

    data class ToggleLayerEnabled(val layerId: String) : EditorIntent

    data class SetBlendMode(val layerId: String, val mode: BlendMode) : EditorIntent

    data class SetLayerTiming(val layerId: String, val startMs: Long, val durationMs: Long) : EditorIntent

    /** Combined drag / pinch / twist from the preview gizmo. */
    data class NudgeTransform(
        val layerId: String,
        val dx: Float,
        val dy: Float,
        val scaleFactor: Float,
        val rotationDelta: Float,
    ) : EditorIntent

    data class SetPropertyValue(val layerId: String, val property: AnimatableProperty, val value: Float) : EditorIntent

    data class SetKeyframe(val layerId: String, val property: AnimatableProperty, val timeMs: Long, val value: Float) : EditorIntent

    data class RemoveKeyframe(val layerId: String, val property: AnimatableProperty, val index: Int) : EditorIntent

    data class ClearKeyframes(val layerId: String, val property: AnimatableProperty) : EditorIntent

    data class SetKeyframeEasing(val layerId: String, val property: AnimatableProperty, val index: Int, val easing: Easing) : EditorIntent

    data class UpdateText(val layerId: String, val text: String) : EditorIntent

    data class UpdateTextStyle(
        val layerId: String,
        val fontSize: Float? = null,
        val fillColor: Long? = null,
        val strokeWidth: Float? = null,
    ) : EditorIntent

    data class UpdateShape(
        val layerId: String,
        val shape: ShapeType? = null,
        val width: Float? = null,
        val height: Float? = null,
        val radius: Float? = null,
        val fillColor: Long? = null,
    ) : EditorIntent

    data class AddEffect(val layerId: String, val type: EffectType) : EditorIntent

    data class RemoveEffect(val layerId: String, val effectId: String) : EditorIntent

    data class ToggleEffect(val layerId: String, val effectId: String) : EditorIntent

    data class SetEffectIntensity(val layerId: String, val effectId: String, val intensity: Float) : EditorIntent

    data class AddMask(val layerId: String, val mode: MaskMode = MaskMode.Add) : EditorIntent

    data class RemoveMask(val layerId: String, val maskId: String) : EditorIntent

    data class SetMaskFeather(val layerId: String, val maskId: String, val feather: Float) : EditorIntent

    data class SetMaskInverted(val layerId: String, val maskId: String, val inverted: Boolean) : EditorIntent

    data object DismissMessage : EditorIntent
}

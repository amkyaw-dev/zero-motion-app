package com.motion.core.model

import kotlinx.serialization.Serializable

enum class LayerType {
    Image,
    Text,
    Shape,
    Video,
    Null,
}

/**
 * Base of every layer in a composition. Layers are drawn in [Composition.layers]
 * order; the last layer is the topmost.
 */
@Serializable
sealed class Layer {
    abstract val id: String
    abstract val name: String
    abstract val startTimeMs: Long
    abstract val durationMs: Long
    abstract val transform: Transform
    abstract val blendMode: BlendMode
    abstract val masks: List<Mask>
    abstract val effects: List<Effect>
    abstract val enabled: Boolean
    abstract val parentId: String
    open val locked: Boolean = false

    open val type: LayerType get() = LayerType.Null
    val endTimeMs: Long get() = startTimeMs + durationMs

    /** True when the layer has entered and not yet left the timeline. */
    fun isActiveAt(timeMs: Long): Boolean =
        enabled && timeMs >= startTimeMs && timeMs < endTimeMs

    /** Layer opacity at [timeMs] (keyframed via transform.opacity). */
    fun opacityAt(timeMs: Long): Float = transform.opacity.valueAt(timeMs)

    companion object {
        fun newId(prefix: String): String = "$prefix-${java.util.UUID.randomUUID().toString().take(8)}"
    }
}

@Serializable
data class ImageLayer(
    override val id: String = Layer.newId("img"),
    override val name: String = "Image",
    override val startTimeMs: Long = 0,
    override val durationMs: Long = 5000,
    override val transform: Transform = Transform(),
    override val blendMode: BlendMode = BlendMode.Normal,
    override val masks: List<Mask> = emptyList(),
    override val effects: List<Effect> = emptyList(),
    override val enabled: Boolean = true,
    override val parentId: String = "",
    val assetId: String = "",
    val sourceWidth: Int = 0,
    val sourceHeight: Int = 0,
) : Layer() {
    override val type: LayerType get() = LayerType.Image
}

@Serializable
data class TextLayer(
    override val id: String = Layer.newId("txt"),
    override val name: String = "Text",
    override val startTimeMs: Long = 0,
    override val durationMs: Long = 5000,
    override val transform: Transform = Transform(),
    override val blendMode: BlendMode = BlendMode.Normal,
    override val masks: List<Mask> = emptyList(),
    override val effects: List<Effect> = emptyList(),
    override val enabled: Boolean = true,
    override val parentId: String = "",
    val text: String = "Hello",
    val fontFamily: String = "sans-serif",
    val fontSize: Float = 48f,
    val fontWeight: Int = 400,
    val fillColor: Long = 0xFFFFFFFF,
    val strokeColor: Long = 0xFF000000,
    val strokeWidth: Float = 0f,
    val letterSpacing: Float = 0f,
    val lineHeight: Float = 1.2f,
    val textAlign: TextAlign = TextAlign.Left,
) : Layer() {
    override val type: LayerType get() = LayerType.Text
}

enum class TextAlign { Left, Center, Right }

@Serializable
data class ShapeLayer(
    override val id: String = Layer.newId("shp"),
    override val name: String = "Shape",
    override val startTimeMs: Long = 0,
    override val durationMs: Long = 5000,
    override val transform: Transform = Transform(),
    override val blendMode: BlendMode = BlendMode.Normal,
    override val masks: List<Mask> = emptyList(),
    override val effects: List<Effect> = emptyList(),
    override val enabled: Boolean = true,
    override val parentId: String = "",
    val shape: ShapeType = ShapeType.Rectangle,
    val width: Float = 200f,
    val height: Float = 200f,
    val radius: Float = 0f,
    val fillColor: Long = 0xFF7C4DFF,
    val strokeColor: Long = 0xFF000000,
    val strokeWidth: Float = 0f,
) : Layer() {
    override val type: LayerType get() = LayerType.Shape
}

enum class ShapeType { Rectangle, Ellipse, Triangle, Star, Hexagon, Line }

@Serializable
data class VideoLayer(
    override val id: String = Layer.newId("vid"),
    override val name: String = "Video",
    override val startTimeMs: Long = 0,
    override val durationMs: Long = 5000,
    override val transform: Transform = Transform(),
    override val blendMode: BlendMode = BlendMode.Normal,
    override val masks: List<Mask> = emptyList(),
    override val effects: List<Effect> = emptyList(),
    override val enabled: Boolean = true,
    override val parentId: String = "",
    val assetId: String = "",
    val sourceWidth: Int = 0,
    val sourceHeight: Int = 0,
    val fps: Float = 24f,
    val volume: Property = Property(1f),
    val loop: Boolean = true,
) : Layer() {
    override val type: LayerType get() = LayerType.Video
}

@Serializable
data class NullLayer(
    override val id: String = Layer.newId("nul"),
    override val name: String = "Null",
    override val startTimeMs: Long = 0,
    override val durationMs: Long = 5000,
    override val transform: Transform = Transform(),
    override val blendMode: BlendMode = BlendMode.Normal,
    override val masks: List<Mask> = emptyList(),
    override val effects: List<Effect> = emptyList(),
    override val enabled: Boolean = true,
    override val parentId: String = "",
) : Layer() {
    override val type: LayerType get() = LayerType.Null
}
package com.motion.core.model

import kotlinx.serialization.Serializable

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

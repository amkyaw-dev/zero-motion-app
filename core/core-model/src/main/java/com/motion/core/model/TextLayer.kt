package com.motion.core.model

import kotlinx.serialization.Serializable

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

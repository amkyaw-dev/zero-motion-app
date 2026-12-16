package com.motion.core.model

import kotlinx.serialization.Serializable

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

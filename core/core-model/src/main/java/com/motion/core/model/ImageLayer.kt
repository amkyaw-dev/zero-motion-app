package com.motion.core.model

import kotlinx.serialization.Serializable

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

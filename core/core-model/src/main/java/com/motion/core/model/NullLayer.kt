package com.motion.core.model

import kotlinx.serialization.Serializable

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

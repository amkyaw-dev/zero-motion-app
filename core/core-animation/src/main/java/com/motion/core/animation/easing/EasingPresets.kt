package com.motion.core.animation.easing

import com.motion.core.model.Easing

/**
 * Named easing presets exposed to the UI picker.
 */
enum class EasingPresets(val label: String, val easing: Easing) {
    Linear("Linear", Easing.Linear),
    EaseIn("Ease In", Easing.EaseIn),
    EaseOut("Ease Out", Easing.EaseOut),
    EaseInOut("Ease In/Out", Easing.EaseInOut),

    EaseInQuad("In Quad", Easing(0.55f, 0.09f, 0.68f, 0.53f)),
    EaseOutQuad("Out Quad", Easing(0.25f, 0.46f, 0.45f, 0.94f)),
    EaseInOutQuad("In/Out Quad", Easing(0.45f, 0.03f, 0.52f, 0.96f)),

    EaseInCubic("In Cubic", Easing(0.55f, 0.06f, 0.68f, 0.19f)),
    EaseOutCubic("Out Cubic", Easing(0.22f, 0.61f, 0.36f, 1f)),
    EaseInOutCubic("In/Out Cubic", Easing(0.65f, 0f, 0.35f, 1f)),

    EaseInExpo("In Expo", Easing(0.95f, 0.05f, 0.8f, 0.04f)),
    EaseOutExpo("Out Expo", Easing(0.19f, 1f, 0.22f, 1f)),
    EaseInOutExpo("In/Out Expo", Easing(0.87f, 0f, 0.13f, 1f)),
}
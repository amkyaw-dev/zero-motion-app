package com.motion.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motion.ui.theme.Cyan400
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.Violet500

/**
 * Zero Motion action button.
 *
 *  - `Primary`   – violet→cyan gradient (default CTA).
 *  - `Secondary` – outlined, quiet (contextual actions).
 *  - `Ghost`     – text-only, used in dense toolbars.
 */
@Composable
fun MotionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: Variant = Variant.Primary,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    val shape = RoundedCornerShape(14.dp)

    val background = when (variant) {
        Variant.Primary -> Brush.horizontalGradient(
            listOf(Violet500, Color(0xFF6A4BFF), Cyan400.copy(alpha = 0.85f)),
        )
        Variant.Secondary -> SolidColor(MaterialTheme.colorScheme.surfaceContainer)
        Variant.Ghost -> SolidColor(Color.Transparent)
    }
    val border = if (variant == Variant.Secondary) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    } else {
        null
    }
    val textColor = when (variant) {
        Variant.Primary -> TextHigh
        Variant.Secondary -> MaterialTheme.colorScheme.onSurface
        Variant.Ghost -> MaterialTheme.colorScheme.primary
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = if (enabled) 1f else 0.4f
        },
        shape = shape,
        color = Color.Transparent,
        border = border,
        interactionSource = interaction,
    ) {
        Box(
            Modifier
                .clip(shape)
                .background(background)
                .defaultMinSize(minHeight = 44.dp)
                .padding(contentPadding)
                .alpha(if (enabled) 1f else 0.4f),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    icon()
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                )
            }
        }
    }
}

enum class Variant { Primary, Secondary, Ghost }

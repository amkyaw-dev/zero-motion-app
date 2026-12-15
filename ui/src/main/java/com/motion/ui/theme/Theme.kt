package com.motion.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkScheme = darkColorScheme(
    primary = Violet500,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Ink700,
    onPrimaryContainer = Violet200,
    secondary = Cyan400,
    onSecondary = Color(0xFF06251F),
    secondaryContainer = Color(0xFF0E2E29),
    onSecondaryContainer = Cyan300,
    tertiary = Amber400,
    onTertiary = Color(0xFF2B1600),
    background = Black900,
    onBackground = TextHigh,
    surface = Ink850,
    onSurface = TextHigh,
    surfaceVariant = Ink700,
    onSurfaceVariant = TextMid,
    surfaceContainer = Ink800,
    surfaceContainerHigh = Ink700,
    surfaceContainerHighest = Ink600,
    outline = LineDim,
    outlineVariant = Color(0xFF2E3347),
    error = Danger,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF43101A),
    onErrorContainer = Color(0xFFFFB3C1),
)

private val LightScheme = lightColorScheme(
    primary = Violet500,
    onPrimary = Color.White,
    secondary = Color(0xFF179C85),
    background = Color(0xFFF6F6FA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECE9F8),
    onSurface = Color(0xFF1A1B22),
    onBackground = Color(0xFF1A1B22),
    onSurfaceVariant = Color(0xFF45475C),
    outline = Color(0xFFC8C8D8),
)

private val MotionShapes = Shapes(
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
)

@Composable
fun MotionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val scheme: ColorScheme = if (darkTheme) DarkScheme else LightScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = MotionTypography,
        shapes = MotionShapes,
        content = content,
    )
}
package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LovGptLightColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF4C1D95),
    secondary = BrightCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = VividViolet,
    onTertiary = Color.White,
    background = LavenderBgTop,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = CardSoftLavender,
    onSurfaceVariant = InkSecondary,
    outline = CardBorderSoft,
    outlineVariant = Color(0xFFEDE9FE),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorBgLight,
    onErrorContainer = ErrorRed
)

private val LovGptShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LovGpt2Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LovGptLightColorScheme,
        typography = Typography,
        shapes = LovGptShapes,
        content = content
    )
}

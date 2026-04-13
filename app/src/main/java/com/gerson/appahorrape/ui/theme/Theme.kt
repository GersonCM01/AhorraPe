package com.gerson.appahorrape.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnSurface,

    secondary = Secondary,
    onSecondary = OnSecondary,

    tertiary = Tertiary,
    onTertiary = OnTertiary,

    background = Background,
    onBackground = OnSurface,

    surface = Surface,
    onSurface = OnSurface,

    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = OnSurfaceVariant,

    outlineVariant = OutlineVariant,
    surfaceTint = SurfaceTint
)

private val DarkColors = darkColorScheme(
    primary = PrimaryContainer,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Primary,
    onPrimaryContainer = Color(0xFFFFFFFF),

    secondary = SecondaryFixedDim,
    onSecondary = OnSurface,

    tertiary = TertiaryFixed,
    onTertiary = OnSurface,

    background = Color(0xFF121416),
    onBackground = Color(0xFFF5F6F7),

    surface = Color(0xFF171A1C),
    onSurface = Color(0xFFF5F6F7),

    surfaceVariant = Color(0xFF22272A),
    onSurfaceVariant = Color(0xFFB8C0C5),

    outlineVariant = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    surfaceTint = PrimaryContainer
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AppAhorraPeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
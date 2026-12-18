package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = LinggauCrimson,
    onPrimary = Color.White,
    primaryContainer = LinggauCrimsonContainer,
    onPrimaryContainer = LinggauOnCrimsonContainer,
    secondary = BukitSulapEmerald,
    onSecondary = Color.White,
    secondaryContainer = BukitSulapContainer,
    onSecondaryContainer = BukitSulapOnContainer,
    tertiary = SilampariAmber,
    onTertiary = Color.White,
    tertiaryContainer = SilampariAmberContainer,
    onTertiaryContainer = SilampariOnAmberContainer,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = PaperBackground,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PaperSurfaceLow,
    surfaceContainer = PaperSurface,
    surfaceContainerHigh = PaperSurfaceHigh,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = NightCrimson,
    onPrimary = NightOnCrimson,
    primaryContainer = NightCrimsonContainer,
    onPrimaryContainer = NightOnCrimsonContainer,
    secondary = NightEmerald,
    onSecondary = NightOnEmerald,
    secondaryContainer = NightEmeraldContainer,
    onSecondaryContainer = NightOnEmeraldContainer,
    tertiary = NightAmber,
    onTertiary = NightOnAmber,
    tertiaryContainer = NightAmberContainer,
    onTertiaryContainer = NightOnAmberContainer,
    background = NightBackground,
    onBackground = NightInkPrimary,
    surface = NightBackground,
    onSurface = NightInkPrimary,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightInkSecondary,
    surfaceContainerLowest = Color(0xFF0B0C0E),
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KabarLinggauTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

package com.neuroverse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = NeuroIndigo,
    onPrimary = Color.White,
    primaryContainer = BrainContainer,
    onPrimaryContainer = NeuroIndigoDark,
    secondary = EnglishPrimary,
    onSecondary = Color.White,
    secondaryContainer = EnglishContainer,
    onSecondaryContainer = Color(0xFF0A4D47),
    tertiary = EnglishAccent,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    error = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8C9EFF),
    onPrimary = Color(0xFF0D1442),
    primaryContainer = Color(0xFF23307A),
    onPrimaryContainer = Color(0xFFE8ECFF),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = XpAmber,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    error = Color(0xFFF87171)
)

@Composable
fun NeuroverseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = NeuroverseTypography,
        content = content
    )
}

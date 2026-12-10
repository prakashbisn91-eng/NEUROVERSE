package com.neuroverse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun NeuroverseTheme(
    darkTheme: Boolean = false,
    accentStyle: String = "COSMIC",
    content: @Composable () -> Unit
) {
    val primaryLight = when (accentStyle) {
        "EMERALD" -> Color(0xFF047857)
        "AMBER" -> Color(0xFFD97706)
        "ROYAL" -> Color(0xFF7C3AED)
        else -> NeuroIndigo
    }
    val primaryDark = when (accentStyle) {
        "EMERALD" -> Color(0xFF34D399)
        "AMBER" -> Color(0xFFFBBF24)
        "ROYAL" -> Color(0xFFA78BFA)
        else -> Color(0xFF8C9EFF)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryDark,
            onPrimary = Color(0xFF0D1442),
            primaryContainer = Color(0xFF1E293B),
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
    } else {
        lightColorScheme(
            primary = primaryLight,
            onPrimary = Color.White,
            primaryContainer = primaryLight.copy(alpha = 0.14f),
            onPrimaryContainer = primaryLight,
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
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NeuroverseTypography,
        content = content
    )
}

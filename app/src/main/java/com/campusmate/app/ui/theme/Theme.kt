package com.campusmate.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Material 3 Color Scheme tailored for CampusMate
private val LightColorScheme = lightColorScheme(
    primary = CampusPrimary,
    onPrimary = CampusOnPrimary,
    primaryContainer = CampusPrimaryContainer,
    onPrimaryContainer = CampusOnPrimaryContainer,
    secondary = CampusSecondary,
    onSecondary = CampusOnSecondary,
    secondaryContainer = CampusSecondaryContainer,
    onSecondaryContainer = CampusOnSecondaryContainer,
    tertiary = CampusTertiary,
    onTertiary = CampusOnTertiary,
    tertiaryContainer = CampusTertiaryContainer,
    onTertiaryContainer = CampusOnTertiaryContainer,
    background = CampusBackground,
    onBackground = CampusOnBackground,
    surface = CampusSurface,
    onSurface = CampusOnSurface,
    surfaceVariant = CampusSurfaceVariant,
    onSurfaceVariant = CampusOnSurfaceVariant
)

@Composable
fun CampusMateTheme(content: @Composable () -> Unit) {
    // We enforce the clean, modern light theme by default as specified in design requirements
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

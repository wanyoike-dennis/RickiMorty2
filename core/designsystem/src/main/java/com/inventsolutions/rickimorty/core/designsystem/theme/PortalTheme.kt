package com.inventsolutions.rickimorty.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = PortalGreen,
    onPrimary = Color(0xFF18210D),
    secondary = PortalViolet,
    onSecondary = Color(0xFF171220),
    tertiary = PortalViolet,
    background = SpaceBackground,
    onBackground = SpaceText,
    surface = SpaceSurface,
    onSurface = SpaceText,
    surfaceVariant = SpaceSurfaceVariant,
    onSurfaceVariant = SpaceMutedText,
    outline = SpaceOutline,
    error = Color(0xFFFF7188)
)

private val LightColors = lightColorScheme(
    primary = PortalGreenDeep,
    onPrimary = Color(0xFF14200A),
    secondary = PortalViolet,
    tertiary = PortalViolet
)

@Composable
fun PortalTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = PortalTypography,
        content = content
    )
}

package com.inventsolutions.rickimorty.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = PortalGreen,
    onPrimary = SpaceBackground,
    secondary = PortalMint,
    onSecondary = SpaceBackground,
    tertiary = PortalBlue,
    background = SpaceBackground,
    onBackground = SpaceText,
    surface = SpaceSurface,
    onSurface = SpaceText,
    surfaceVariant = SpaceSurfaceVariant,
    onSurfaceVariant = SpaceMutedText,
    outline = SpaceOutline
)

private val LightColors = lightColorScheme(
    primary = PortalGreenDeep,
    onPrimary = SpaceBackground,
    secondary = PortalMint,
    tertiary = PortalBlue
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

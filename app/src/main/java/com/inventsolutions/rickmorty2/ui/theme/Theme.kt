package com.inventsolutions.rickimorty.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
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

private val LightColorScheme = lightColorScheme(
    primary = PortalGreenDeep,
    secondary = PortalMint,
    tertiary = PortalBlue
)

@Composable
fun RickiMortyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}

package com.inventsolutions.rickimorty.ui.theme

import androidx.compose.runtime.Composable
import com.inventsolutions.rickimorty.core.designsystem.theme.PortalTheme

@Composable
fun RickiMortyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    PortalTheme(darkTheme = darkTheme, content = content)
}

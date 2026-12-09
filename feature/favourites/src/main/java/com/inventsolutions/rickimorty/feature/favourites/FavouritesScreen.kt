package com.inventsolutions.rickimorty.feature.favourites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader

@Composable
fun FavouritesScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        SectionHeader(
            title = "Your favourites",
            subtitle = "Keep the people and places you want to revisit."
        )
        EmptyState(
            title = "Nothing saved yet",
            message = "Favourite characters and locations will be collected here.",
            icon = Icons.Outlined.FavoriteBorder,
            modifier = Modifier.weight(1f)
        )
    }
}

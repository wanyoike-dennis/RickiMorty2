package com.inventsolutions.rickimorty.feature.episodes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader

@Composable
fun EpisodesScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        SectionHeader(
            title = "Episode archive",
            subtitle = "Every adventure, in one place."
        )
        EmptyState(
            title = "The archive is quiet",
            message = "Episodes and their character appearances will be added when the API data layer is implemented.",
            icon = Icons.Outlined.PlayCircleOutline,
            modifier = Modifier.weight(1f)
        )
    }
}

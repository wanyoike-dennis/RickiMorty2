package com.inventsolutions.rickimorty.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.PortalCard
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        SectionHeader(
            title = "Settings",
            subtitle = "Tune your multiverse experience."
        )
        PortalCard {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
            Text(
                "Portal-dark theme is active. Theme preferences will be added with persistent settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        PortalCard {
            Text("About RickiMorty 2.0", style = MaterialTheme.typography.titleMedium)
            Text(
                "Explore characters, locations and episodes from across the multiverse.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

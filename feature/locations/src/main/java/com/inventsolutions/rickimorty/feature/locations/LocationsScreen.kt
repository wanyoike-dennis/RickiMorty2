package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader

@Composable
fun LocationsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        SectionHeader(
            title = "Locations",
            subtitle = "Plan your next interdimensional stop."
        )
        EmptyState(
            title = "No coordinates loaded",
            message = "Worlds, dimensions and resident lists will appear here in the locations feature phase.",
            icon = Icons.Outlined.Public,
            modifier = Modifier.weight(1f)
        )
    }
}

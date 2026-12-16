package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.ErrorState
import com.inventsolutions.rickimorty.core.designsystem.component.LoadingState
import com.inventsolutions.rickimorty.core.designsystem.component.PortalCard
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader
import com.inventsolutions.rickimorty.domain.model.ResidentCharacter

@Composable
fun LocationDetailsScreen(
    locationId: Int,
    onResidentClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LocationsViewModel = hiltViewModel()
) {
    val state by viewModel.detailsState.collectAsState()
    val savedLocationIds by viewModel.savedLocationIds.collectAsState()
    LaunchedEffect(locationId) { viewModel.loadDetails(locationId) }

    when (val result = state) {
        LocationDetailsUiState.Loading -> LoadingState(
            "Opening location records…",
            modifier.fillMaxSize().padding(32.dp)
        )
        is LocationDetailsUiState.Error -> ErrorState(
            result.message,
            viewModel::retryDetails,
            modifier.fillMaxSize().padding(28.dp)
        )
        is LocationDetailsUiState.Success -> {
            val location = result.location
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (location.isPartial) {
                    item {
                        Text("Some resident records could not be refreshed. The list may be incomplete.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (result.isOfflineSnapshot) {
                    item {
                        Text("OFFLINE CACHED SNAPSHOT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            SectionHeader(
                                title = location.name,
                                subtitle = if (result.isOfflineSnapshot) "Location #${location.id} · offline cached snapshot" else "Location #${location.id} · ${location.residents.size} known residents"
                            )
                        }
                        IconButton(onClick = { viewModel.toggleSaved(location) }) {
                            Icon(
                                imageVector = if (location.id in savedLocationIds) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (location.id in savedLocationIds) "Remove from saved" else "Save location",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                item {
                    PortalCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DetailValue("Location type", location.type)
                            DetailValue("Dimension", location.dimension)
                            DetailValue("Resident count", if (result.isOfflineSnapshot && location.residents.isEmpty()) "Unavailable in this snapshot" else location.residents.size.toString())
                        }
                    }
                }
                item {
                    SectionHeader(
                        title = "Known residents",
                        subtitle = "Select a resident to open their character file."
                    )
                }
                if (location.residents.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No residents listed",
                            message = if (result.isOfflineSnapshot) "No resident records were available in the cached snapshot." else "The API has no resident records for this location.",
                            icon = Icons.Outlined.Public,
                            modifier = Modifier.padding(vertical = 28.dp)
                        )
                    }
                } else {
                    items(location.residents, key = ResidentCharacter::id) { resident ->
                        ResidentRow(resident, onClick = { onResidentClick(resident.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "Unknown" }, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ResidentRow(resident: ResidentCharacter, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = resident.imageUrl,
                contentDescription = resident.name,
                modifier = Modifier.size(64.dp).clip(CircleShape)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(resident.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${resident.status} · ${resident.species}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

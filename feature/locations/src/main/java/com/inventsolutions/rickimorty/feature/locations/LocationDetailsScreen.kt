package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.ErrorState
import com.inventsolutions.rickimorty.domain.model.LocationDetails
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
        LocationDetailsUiState.Loading -> Box(
            modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Opening dimensional records…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        is LocationDetailsUiState.Error -> ErrorState(
            result.message,
            viewModel::retryDetails,
            modifier.fillMaxSize().padding(28.dp)
        )
        is LocationDetailsUiState.Success -> {
            val location = result.location
            val accent = locationAccent(location.type)
            LazyColumn(
                modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    LocationHero(
                        location = location,
                        accent = accent,
                        isSaved = location.id in savedLocationIds,
                        isOffline = result.isOfflineSnapshot,
                        onToggleSaved = { viewModel.toggleSaved(location) }
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LocationStat("TYPE", location.type.ifBlank { "Unknown" }, Modifier.weight(1f))
                        LocationStat(
                            "DIMENSION",
                            location.dimension.takeIf { it.isNotBlank() && !it.equals("unknown", true) } ?: "Unknown",
                            Modifier.weight(1.25f)
                        )
                        LocationStat("RESIDENTS", location.residents.size.toString(), Modifier.weight(0.85f))
                    }
                }
                if (location.isPartial || result.isOfflineSnapshot) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = when {
                                    result.isOfflineSnapshot -> "Offline snapshot · some resident details may not be available."
                                    else -> "Some resident records could not be refreshed. This list may be incomplete."
                                },
                                modifier = Modifier.padding(13.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "LIFE FORMS DETECTED",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Known residents",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            if (location.residents.isEmpty()) "No resident records are available for this coordinate."
                            else "${location.residents.size} recorded ${if (location.residents.size == 1) "resident" else "residents"} · Select one to view their character file.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (location.residents.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No residents listed",
                            message = if (result.isOfflineSnapshot) "Resident records were not included in this offline snapshot." else "The API has no resident records for this location.",
                            icon = Icons.Outlined.Public,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(vertical = 18.dp)
                        )
                    }
                } else {
                    items(location.residents, key = ResidentCharacter::id) { resident ->
                        ResidentRow(
                            resident = resident,
                            modifier = Modifier.padding(horizontal = 18.dp),
                            onClick = { onResidentClick(resident.id) }
                        )
                    }
                }
                item { Spacer(Modifier.height(4.dp)) }
            }
        }
    }
}

@Composable
private fun LocationHero(
    location: LocationDetails,
    accent: Color,
    isSaved: Boolean,
    isOffline: Boolean,
    onToggleSaved: () -> Unit
) {
    val icon = locationIcon(location.type)
    Box(
        modifier = Modifier.fillMaxWidth().height(292.dp)
            .background(
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = 0.34f),
                        Color(0xFF15132A),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 34.dp, end = 20.dp)
                .size(190.dp).clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.02f), Color.Transparent)
                    )
                )
        )
        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 46.dp, end = 42.dp).size(132.dp),
            shape = CircleShape,
            color = accent.copy(alpha = 0.12f)
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.padding(32.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 38.dp, start = 18.dp, end = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleSaved) {
                Icon(
                    if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isSaved) "Remove location from saved" else "Save location",
                    tint = if (isSaved) Color(0xFFFF9BCB) else Color.White
                )
            }
        }
        Column(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "DIMENSIONAL COORDINATE  /  #${location.id.toString().padStart(3, '0')}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                location.name,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = accent.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                    Text(
                        location.type.ifBlank { "Unknown type" },
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        color = accent,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isOffline) {
                    Text("OFFLINE COPY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun LocationStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(82.dp),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ResidentRow(
    resident: ResidentCharacter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val statusColor = when (resident.status.lowercase()) {
        "alive" -> Color(0xFF79C9A5)
        "dead" -> Color(0xFFFF777F)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        AsyncImage(
            model = resident.imageUrl,
            contentDescription = resident.name,
            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(14.dp))
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                resident.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(statusColor))
                Text(
                    listOf(resident.status, resident.species).filter(String::isNotBlank).joinToString(" · ").ifBlank { "Unknown classification" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = "Open ${resident.name}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun locationIcon(type: String) = when {
    type.contains("station", true) || type.contains("spacecraft", true) -> Icons.Outlined.RocketLaunch
    type.contains("microverse", true) -> Icons.Outlined.Science
    type.contains("tv", true) -> Icons.Outlined.Tv
    type.contains("resort", true) || type.contains("hotel", true) -> Icons.Outlined.Hotel
    type.contains("dream", true) || type.contains("fantasy", true) -> Icons.Outlined.Explore
    else -> Icons.Outlined.Public
}

private fun locationAccent(type: String): Color = when {
    type.contains("station", true) || type.contains("spacecraft", true) -> Color(0xFF8DB7FF)
    type.contains("planet", true) -> Color(0xFF79C9A5)
    type.contains("microverse", true) -> Color(0xFFBE9BFF)
    type.contains("tv", true) -> Color(0xFFFFC078)
    type.contains("resort", true) || type.contains("hotel", true) -> Color(0xFFFFA3C7)
    type.contains("dream", true) || type.contains("fantasy", true) -> Color(0xFFFFD27D)
    else -> Color(0xFF9DABFF)
}

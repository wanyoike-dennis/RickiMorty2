package com.inventsolutions.rickimorty.feature.locations

import android.content.Intent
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
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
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
            var selectedStatus by remember(location.id) { mutableStateOf("All") }
            val aliveCount = location.residents.count { it.status.equals("alive", true) }
            val deadCount = location.residents.count { it.status.equals("dead", true) }
            val unknownCount = location.residents.size - aliveCount - deadCount
            val visibleResidents = remember(location.residents, selectedStatus) {
                when (selectedStatus) {
                    "Alive" -> location.residents.filter { it.status.equals("alive", true) }
                    "Dead" -> location.residents.filter { it.status.equals("dead", true) }
                    "Unknown" -> location.residents.filter { !it.status.equals("alive", true) && !it.status.equals("dead", true) }
                    else -> location.residents
                }
            }
            val residentRows = visibleResidents.chunked(2)
            LazyColumn(
                modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            Modifier.weight(1f)
                        )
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
                                text = if (result.isOfflineSnapshot) "Offline snapshot · some resident details may not be available."
                                else "Some resident records could not be refreshed. This list may be incomplete.",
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
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("LIFE FORMS DETECTED", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Known residents", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                        Text(
                            "${location.residents.size} known ${if (location.residents.size == 1) "resident" else "residents"}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", letterSpacing = (-0.2).sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (location.residents.size >= 10) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                StatusSummary("ALIVE", aliveCount, Color(0xFF79C9A5), Modifier.weight(1f))
                                StatusSummary("DEAD", deadCount, Color(0xFFFF777F), Modifier.weight(1f))
                                StatusSummary("UNKNOWN", unknownCount, Color(0xFFFFC078), Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf("All", "Alive", "Dead", "Unknown").forEach { status ->
                                    FilterChip(
                                        selected = selectedStatus == status,
                                        onClick = { selectedStatus = status },
                                        label = { Text(status) }
                                    )
                                }
                            }
                        }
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
                } else if (visibleResidents.isEmpty()) {
                    item {
                        EmptyState(title = "No matching residents", message = "Choose another status to see more residents.",
                            icon = Icons.Outlined.Public, modifier = Modifier.padding(horizontal = 18.dp))
                    }
                } else {
                    items(residentRows, key = { row -> row.first().id }) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { resident ->
                                ResidentGridCard(
                                    resident = resident,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onResidentClick(resident.id) }
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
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
    val context = LocalContext.current
    val icon = locationIcon(location.type)
    Box(
        modifier = Modifier.fillMaxWidth().height(292.dp)
            .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.38f), Color(0xFF15132A), MaterialTheme.colorScheme.background)))
    ) {
        Box(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 34.dp, end = 20.dp).size(190.dp)
                .clip(CircleShape).background(Brush.radialGradient(listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.02f), Color.Transparent)))
        )
        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 46.dp, end = 42.dp).size(132.dp),
            shape = CircleShape, color = accent.copy(alpha = 0.12f)
        ) { Icon(icon, null, tint = accent, modifier = Modifier.padding(32.dp)) }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 36.dp, start = 18.dp, end = 12.dp),
            horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "${location.name} · ${location.type} · Rick and Morty location #${location.id}")
                }
                context.startActivity(Intent.createChooser(share, "Share location"))
            }) {
                Icon(Icons.Outlined.Share, contentDescription = "Share location", tint = Color.White)
            }
            IconButton(onClick = onToggleSaved) {
                Icon(
                    if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isSaved) "Remove location from saved" else "Save location",
                    tint = if (isSaved) Color(0xFF79C9A5) else Color.White
                )
            }
        }
        Column(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("DIMENSIONAL COORDINATE  /  #${location.id.toString().padStart(3, '0')}",
                style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(location.name, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = accent.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                    Text(location.type.ifBlank { "Unknown type" }, Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        color = accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                if (isOffline) Text("OFFLINE COPY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun LocationStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().height(82.dp), shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatusSummary(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = color.copy(alpha = 0.11f)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(count.toString(), style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ResidentGridCard(resident: ResidentCharacter, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val statusColor = when (resident.status.lowercase()) {
        "alive" -> Color(0xFF79C9A5)
        "dead" -> Color(0xFFFF777F)
        else -> Color(0xFFFFC078)
    }
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.surfaceVariant)) {
                AsyncImage(model = resident.imageUrl, contentDescription = resident.name,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    shape = RoundedCornerShape(50), color = Color(0xE6090817)
                ) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(statusColor))
                        Text(resident.status.uppercase().ifBlank { "UNKNOWN" }, style = MaterialTheme.typography.labelSmall,
                            color = statusColor, fontWeight = FontWeight.Bold)
                    }
                }
                Icon(Icons.Outlined.ChevronRight, contentDescription = "Open ${resident.name}",
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(25.dp)
                        .clip(CircleShape).background(Color(0xCC090817)).padding(4.dp), tint = Color.White)
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(resident.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(resident.species.ifBlank { "Unknown species" }, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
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

package com.inventsolutions.rickimorty.feature.characterdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState as rememberHorizontalScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeAppearance

@Composable
fun CharacterDetailsScreen(
    characterId: Int,
    onBack: () -> Unit = {},
    onShare: (String) -> Unit = {},
    onLocationClick: (Int) -> Unit = {},
    onEpisodeClick: (Int) -> Unit = {},
    onRelatedCharacterClick: (Int) -> Unit = {},
    viewModel: CharacterDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()
    LaunchedEffect(characterId) { viewModel.load(characterId) }
    when (val current = state) {
        CharacterDetailsUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Opening interdimensional file…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        is CharacterDetailsUiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Signal lost", style = MaterialTheme.typography.titleLarge)
                Text(current.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = viewModel::retry) { Text("Reconnect") }
            }
        }
        is CharacterDetailsUiState.Success -> CharacterDetailsContent(
            current.character, isSaved, viewModel::toggleSaved, current.isOfflineSnapshot,
            onBack, { onShare(current.character.name) }, onLocationClick, onEpisodeClick, onRelatedCharacterClick
        )
    }
}

@Composable
private fun CharacterDetailsContent(
    character: CharacterDetails,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    isOfflineSnapshot: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onLocationClick: (Int) -> Unit,
    onEpisodeClick: (Int) -> Unit,
    onRelatedCharacterClick: (Int) -> Unit
) {
    val statusColor = when (character.status.lowercase()) {
        "alive" -> Color(0xFFB7F36B)
        "dead" -> Color(0xFFFF777F)
        else -> MaterialTheme.colorScheme.tertiary
    }
    val scrollState = rememberScrollState()
    val barProgress = ((scrollState.value - 90f) / 180f).coerceIn(0f, 1f)

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(430.dp)) {
                AsyncImage(
                    model = character.imageUrl,
                    contentDescription = character.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color(0x44000000),
                            0.34f to Color.Transparent,
                            0.48f to MaterialTheme.colorScheme.background.copy(alpha = 0.12f),
                            0.72f to MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                            1f to MaterialTheme.colorScheme.background
                        )
                    )
                )
                Column(
                    Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("MULTIVERSE PERSONNEL FILE", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Surface(color = Color(0xCC090817), shape = RoundedCornerShape(50)) {
                            Text("#${character.id.toString().padStart(3, '0')}",
                                Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                color = Color.White, style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(character.name, style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Black,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (isOfflineSnapshot) Text("OFFLINE CACHED COPY", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = statusColor.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                            Text(character.status.uppercase(), Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                color = statusColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Card(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailStat("SPECIES", character.species, Modifier.weight(1f))
                    StatDivider()
                    DetailStat("GENDER", character.gender, Modifier.weight(1f))
                    StatDivider()
                    DetailStat("EPISODES", character.episodeAppearances.size.toString(), Modifier.weight(1f))
                }
            }

            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (character.type.isNotBlank()) {
                    DetailSection("Additional classification", "01 / BIOLOGY") {
                        DetailRow("Type", character.type)
                    }
                }
                DetailSection("Dimensional coordinates", "02 / WHEREABOUTS") {
                    LocationCoordinate("Origin dimension", character.originName, character.originId, onLocationClick)
                    LocationCoordinate("Last detected location", character.locationName, character.locationId, onLocationClick)
                }
                if (character.sameLocationCharacters.isNotEmpty()) {
                    DetailSection("Others at ${character.locationName}", "03 / SAME LOCATION") {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberHorizontalScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            character.sameLocationCharacters.forEach { resident ->
                                Column(
                                    Modifier.width(104.dp).clip(RoundedCornerShape(16.dp))
                                        .clickable { onRelatedCharacterClick(resident.id) }
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    AsyncImage(
                                        model = resident.imageUrl,
                                        contentDescription = resident.name,
                                        modifier = Modifier.size(88.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text(resident.name, style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    Text(resident.status, style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                if (character.isPartial) {
                    Text("Some episode records could not be refreshed. The details shown may be incomplete.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                DetailSection("${character.episodeAppearances.size} episodes", "04 / RECORDED APPEARANCES") {
                    if (character.episodeAppearances.isEmpty()) {
                        Text(if (isOfflineSnapshot) "Episode records are not stored in the offline snapshot." else "No episode records available.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val seasons = remember(character.episodeAppearances) {
                            character.episodeAppearances.mapNotNull { it.episodeCode.takeIf(String::isNotBlank)?.substringBefore('E') }
                                .filter { it.matches(Regex("S\\d{2}")) }.distinct().sorted()
                        }
                        var selectedSeason by remember(character.id) { mutableStateOf("ALL") }
                        val visibleEpisodes = remember(character.episodeAppearances, selectedSeason) {
                            if (selectedSeason == "ALL") character.episodeAppearances
                            else character.episodeAppearances.filter { it.episodeCode.startsWith(selectedSeason) }
                        }
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberHorizontalScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = selectedSeason == "ALL", onClick = { selectedSeason = "ALL" }, label = { Text("All") })
                            seasons.forEach { season ->
                                FilterChip(selected = selectedSeason == season, onClick = { selectedSeason = season },
                                    label = { Text("S${season.removePrefix("S").toIntOrNull() ?: season.removePrefix("S")}") })
                            }
                        }
                        visibleEpisodes.forEachIndexed { index, episode ->
                            EpisodeRow(episode, onClick = { onEpisodeClick(episode.id) })
                            if (index < visibleEpisodes.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }

        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(64.dp)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = barProgress * 0.94f))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroActionButton(onClick = onBack, contentDescription = "Back") {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = Color.White)
                }
                Text(if (barProgress > 0.55f) character.name else "",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroActionButton(onClick = onShare, contentDescription = "Share character") {
                    Icon(Icons.Outlined.Share, null, tint = Color.White)
                }
                HeroActionButton(onClick = onToggleSaved, contentDescription = if (isSaved) "Remove from saved" else "Save character") {
                    Icon(if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, null,
                        tint = if (isSaved) Color(0xFFFF9BCB) else Color.White)
                }
            }
        }
    }
}

@Composable
private fun HeroActionButton(onClick: () -> Unit, contentDescription: String, content: @Composable () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = Color(0xD9090817), modifier = Modifier.size(42.dp).semantics { this.contentDescription = contentDescription }) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun DetailStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold)
        Text(value.ifBlank { "Unknown" }, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StatDivider() {
    Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)))
}

@Composable
private fun DetailSection(title: String, index: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Text(index, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun LocationCoordinate(label: String, value: String, locationId: Int?, onClick: (Int) -> Unit) {
    val known = value.isNotBlank() && !value.equals("unknown", true) && !value.equals("unavailable offline", true)
    Row(
        Modifier.fillMaxWidth()
            .then(if (known && locationId != null) Modifier.clip(RoundedCornerShape(14.dp)).clickable { onClick(locationId) } else Modifier)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Outlined.LocationOn, null,
            tint = if (known) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value.ifBlank { "Unknown" }, style = MaterialTheme.typography.bodyLarge,
                color = if (known) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (known && locationId != null) Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun EpisodeRow(episode: EpisodeAppearance, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)
        .padding(horizontal = 4.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f), shape = RoundedCornerShape(9.dp)) {
            Text(episode.episodeCode.ifBlank { "—" }, Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(episode.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(episode.airDate.ifBlank { "Air date unknown" }, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.92f))
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = "Open episode details",
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

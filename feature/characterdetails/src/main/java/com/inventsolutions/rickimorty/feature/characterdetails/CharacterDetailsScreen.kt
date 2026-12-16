package com.inventsolutions.rickimorty.feature.characterdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeAppearance

@Composable
fun CharacterDetailsScreen(characterId: Int, viewModel: CharacterDetailsViewModel = hiltViewModel()) {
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
        is CharacterDetailsUiState.Success -> CharacterDetailsContent(current.character, isSaved, viewModel::toggleSaved, current.isOfflineSnapshot)
    }
}

@Composable
private fun CharacterDetailsContent(character: CharacterDetails, isSaved: Boolean, onToggleSaved: () -> Unit, isOfflineSnapshot: Boolean) {
    val statusColor = when (character.status.lowercase()) {
        "alive" -> MaterialTheme.colorScheme.primary
        "dead" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.tertiary
    }

    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(370.dp)) {
            AsyncImage(
                model = character.imageUrl,
                contentDescription = character.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.02f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.10f),
                            MaterialTheme.colorScheme.background
                        ),
                        startY = 120f
                    )
                )
            )
            IconButton(
                onClick = onToggleSaved,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isSaved) "Remove from saved" else "Save character",
                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
            }
            Column(
                Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("MULTIVERSE PERSONNEL FILE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(character.name, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                if (isOfflineSnapshot) Text("OFFLINE CACHED COPY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = statusColor.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                        Text(
                            character.status.uppercase(),
                            Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            color = statusColor,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Surface(color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                        Text(
                            character.species,
                            Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.tertiary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DetailSection("Biological classification", "01 / IDENTITY") {
                DetailRow("Species", character.species)
                DetailRow("Type", character.type.ifBlank { "Not classified" })
                DetailRow("Gender", character.gender)
            }
            DetailSection("Dimensional coordinates", "02 / WHEREABOUTS") {
                DetailRow("Origin dimension", character.originName)
                DetailRow("Last detected location", character.locationName)
            }
            if (character.isPartial) {
                Text("Some episode records could not be refreshed. The details shown may be incomplete.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            DetailSection("Recorded appearances", "03 / ARCHIVE  •  ${character.episodeAppearances.size}") {
                if (character.episodeAppearances.isEmpty()) {
                    Text(if (isOfflineSnapshot) "Episode records are not stored in the offline snapshot." else "No episode records available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    character.episodeAppearances.forEach { EpisodeRow(it) }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DetailSection(title: String, index: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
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
private fun EpisodeRow(episode: EpisodeAppearance) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(episode.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        Text(
            listOf(episode.episodeCode, episode.airDate).filter(String::isNotBlank).joinToString("  •  "),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

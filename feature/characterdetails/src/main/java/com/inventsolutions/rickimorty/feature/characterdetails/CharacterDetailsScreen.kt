package com.inventsolutions.rickimorty.feature.characterdetails

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    LaunchedEffect(characterId) { viewModel.load(characterId) }
    when (val current = state) {
        CharacterDetailsUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Loading character profile…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        is CharacterDetailsUiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Unable to load character", style = MaterialTheme.typography.titleLarge)
                Text(current.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = viewModel::retry) { Text("Try again") }
            }
        }
        is CharacterDetailsUiState.Success -> CharacterDetailsContent(current.character)
    }
}

@Composable
private fun CharacterDetailsContent(character: CharacterDetails) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        AsyncImage(character.imageUrl, character.name, Modifier.fillMaxWidth().height(320.dp), contentScale = ContentScale.Crop)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(character.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val statusColor = when (character.status.lowercase()) {
                    "alive" -> MaterialTheme.colorScheme.primary
                    "dead" -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(color = statusColor.copy(alpha = .14f), shape = RoundedCornerShape(50)) {
                    Text(character.status, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = statusColor)
                }
                Text(character.species, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            DetailSection("About") {
                DetailRow("Species", character.species)
                DetailRow("Type", character.type.ifBlank { "—" })
                DetailRow("Gender", character.gender)
            }
            DetailSection("Whereabouts") {
                DetailRow("Origin", character.originName)
                DetailRow("Last known location", character.locationName)
            }
            DetailSection("Episode appearances (" + character.episodeAppearances.size + ")") {
                if (character.episodeAppearances.isEmpty()) Text("No episode appearances available.")
                else character.episodeAppearances.forEach { EpisodeRow(it) }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun EpisodeRow(episode: EpisodeAppearance) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(episode.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Text(listOf(episode.episodeCode, episode.airDate).filter(String::isNotBlank).joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

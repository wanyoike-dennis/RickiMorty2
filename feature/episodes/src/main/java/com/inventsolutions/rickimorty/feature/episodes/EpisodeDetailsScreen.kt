package com.inventsolutions.rickimorty.feature.episodes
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
import androidx.compose.material.icons.outlined.People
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
import com.inventsolutions.rickimorty.domain.model.EpisodeCharacter
@Composable
fun EpisodeDetailsScreen(episodeId: Int, onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier, viewModel: EpisodesViewModel = hiltViewModel()) {
    val state by viewModel.detailsState.collectAsState()
    LaunchedEffect(episodeId) { viewModel.loadDetails(episodeId) }
    when (val result = state) {
        EpisodeDetailsUiState.Loading -> LoadingState("Opening transmission records…", modifier.fillMaxSize().padding(32.dp))
        is EpisodeDetailsUiState.Error -> ErrorState(result.message, viewModel::retryDetails, modifier.fillMaxSize().padding(28.dp))
        is EpisodeDetailsUiState.Success -> {
            val episode = result.episode
            LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (episode.isPartial) item {
                    Text("Some character records could not be refreshed. The list may be incomplete.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (episode.isOfflineSnapshot) {
                    item {
                        Text("OFFLINE CACHED COPY", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
                item { SectionHeader(episode.name, "\${episode.code} · Episode #\${episode.id}") }
                item {
                    PortalCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DetailValue("Episode code", episode.code)
                            DetailValue("Air date", episode.airDate)
                            DetailValue("Character appearances", episode.characters.size.toString())
                        }
                    }
                }
                item { SectionHeader("Character appearances", "Select a character to open their multiverse file.") }
                if (episode.characters.isEmpty()) item {
                    EmptyState("No appearances recorded", "The archive has no character records for this episode.",
                        Icons.Outlined.People, Modifier.padding(vertical = 28.dp))
                } else items(episode.characters, key = EpisodeCharacter::id) { character ->
                    EpisodeCharacterRow(character) { onCharacterClick(character.id) }
                }
            }
        }
    }
}
@Composable private fun DetailValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "Unknown" }, style = MaterialTheme.typography.bodyLarge)
    }
}
@Composable private fun EpisodeCharacterRow(character: EpisodeCharacter, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(character.imageUrl, contentDescription = character.name, modifier = Modifier.size(64.dp).clip(CircleShape))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(character.name, style = MaterialTheme.typography.titleMedium)
                Text("\${character.status} · \${character.species}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

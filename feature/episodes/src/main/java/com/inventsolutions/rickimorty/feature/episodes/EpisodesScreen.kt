package com.inventsolutions.rickimorty.feature.episodes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.inventsolutions.rickimorty.core.designsystem.component.CachedDataNotice
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.ErrorState
import com.inventsolutions.rickimorty.core.designsystem.component.LoadingState
import com.inventsolutions.rickimorty.core.designsystem.component.PortalSearchField
private val seasons = listOf(null to "All", "S01" to "Season 1", "S02" to "Season 2",
    "S03" to "Season 3", "S04" to "Season 4", "S05" to "Season 5")
@Composable
fun EpisodesScreen(modifier: Modifier = Modifier, onEpisodeClick: (Int) -> Unit = {},
    viewModel: EpisodesViewModel = hiltViewModel()) {
    val filters by viewModel.filters.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val episodes = viewModel.episodes.collectAsLazyPagingItems()
    val activeFilterCount = (if (searchText.isNotBlank()) 1 else 0) +
        (if (filters.seasonCode != null) 1 else 0)
    LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = Color.Transparent) {
                Column(Modifier.background(Brush.linearGradient(listOf(Color(0xFF3A2549), Color(0xFF20223E), Color(0xFF173A3D))))
                    .padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("CLASSIFIED TRANSMISSIONS  /  003", style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFD166), fontWeight = FontWeight.Bold)
                    Text("THE STORY SO FAR.", style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF6F2FF), fontWeight = FontWeight.Black)
                    Text("Every experiment, disaster and adventure in the archive.",
                        style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD0C9E5))
                    Text("ARCHIVE CONNECTION  •  LIVE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF69E6C1))
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            PortalSearchField(searchText, viewModel::updateSearch, placeholder = "Search episodes by title", label = "Search episodes")
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text("SEASON INDEX", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                    if (activeFilterCount > 0) {
                        androidx.compose.material3.TextButton(onClick = viewModel::clearFilters) {
                            Text("Clear all ($activeFilterCount)")
                        }
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    seasons.forEach { (code, label) ->
                        val selected = filters.seasonCode == code
                        FilterChip(selected, onClick = { viewModel.updateSeason(code) }, label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary))
                    }
                }
            }
        }
        if (episodes.loadState.refresh is LoadState.Error && episodes.itemCount > 0) {\n            item(span = { GridItemSpan(maxLineSpan) }) {\n                CachedDataNotice(episodes::retry)\n            }\n        }\n        when {
            episodes.loadState.refresh is LoadState.Loading && episodes.itemCount == 0 ->
                item(span = { GridItemSpan(maxLineSpan) }) { LoadingState("Decoding transmissions…", Modifier.padding(top = 42.dp)) }
            episodes.loadState.refresh is LoadState.Error && episodes.itemCount == 0 ->
                item(span = { GridItemSpan(maxLineSpan) }) { ErrorState(
                    "The episode archive is out of reach. Check your connection and try again.",
                    episodes::retry, Modifier.padding(top = 32.dp)) }
            episodes.itemCount == 0 && episodes.loadState.refresh is LoadState.NotLoading ->
                item(span = { GridItemSpan(maxLineSpan) }) { EmptyState("No transmissions found",
                    "Try another title or select a different season.", Icons.Outlined.PlayArrow, Modifier.padding(top = 36.dp)) }
            else -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DECODED TRANSMISSIONS", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                        Text("${episodes.itemCount} episodes loaded", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(episodes.itemCount, key = { index -> episodes[index]?.id ?: index }) { index ->
                    episodes[index]?.let { episode -> EpisodeCard(episode, onClick = { onEpisodeClick(episode.id) }) }
                }
                if (episodes.loadState.append is LoadState.Loading)
                    item(span = { GridItemSpan(maxLineSpan) }) { LoadingState("Opening the next archive page…", Modifier.padding(12.dp)) }
                if (episodes.loadState.append is LoadState.Error)
                    item(span = { GridItemSpan(maxLineSpan) }) { ErrorState("More episodes couldn't be loaded.", episodes::retry, Modifier.padding(12.dp)) }
            }
        }
    }
}

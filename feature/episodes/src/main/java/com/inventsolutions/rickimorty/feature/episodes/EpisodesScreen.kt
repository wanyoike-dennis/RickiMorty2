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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.ErrorState
import com.inventsolutions.rickimorty.core.designsystem.component.LoadingState
import com.inventsolutions.rickimorty.core.designsystem.component.PortalSearchField

private val seasons = listOf(
    null to "All",
    "S01" to "S1",
    "S02" to "S2",
    "S03" to "S3",
    "S04" to "S4",
    "S05" to "S5"
)

private val seasonEpisodeTotals = mapOf(
    "S01" to 11, "S02" to 10, "S03" to 10, "S04" to 10, "S05" to 10
)

@Composable
fun EpisodesScreen(
    modifier: Modifier = Modifier,
    onEpisodeClick: (Int) -> Unit = {},
    viewModel: EpisodesViewModel = hiltViewModel()
) {
    val filters by viewModel.filters.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val episodes = viewModel.episodes.collectAsLazyPagingItems()
    val context = LocalContext.current
    val watchedIds = remember(context) {
        val savedIds = context.getSharedPreferences("episode_progress", android.content.Context.MODE_PRIVATE)
            .getStringSet("watched_episode_ids", emptySet())
            .orEmpty()
            .mapNotNull(String::toIntOrNull)
        mutableStateListOf<Int>().apply { addAll(savedIds) }
    }

    fun toggleWatched(episodeId: Int) {
        if (episodeId in watchedIds) watchedIds.remove(episodeId) else watchedIds.add(episodeId)
        context.getSharedPreferences("episode_progress", android.content.Context.MODE_PRIVATE)
            .edit()
            .putStringSet("watched_episode_ids", watchedIds.map { it.toString() }.toSet())
            .apply()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item {
            PortalSearchField(
                searchText,
                viewModel::updateSearch,
                placeholder = "Search episodes by title"
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                seasons.forEach { (code, label) ->
                    val selected = filters.seasonCode == code
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateSeason(code) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
        when {
            episodes.loadState.refresh is LoadState.Loading && episodes.itemCount == 0 ->
                item { LoadingState("Loading episode archive…", Modifier.padding(top = 42.dp)) }
            episodes.loadState.refresh is LoadState.Error && episodes.itemCount == 0 ->
                item {
                    ErrorState(
                        "The episode archive is out of reach. Check your connection and try again.",
                        episodes::retry,
                        Modifier.padding(top = 32.dp)
                    )
                }
            episodes.itemCount == 0 && episodes.loadState.refresh is LoadState.NotLoading ->
                item {
                    EmptyState(
                        "No episodes found",
                        "Try another title or select a different season.",
                        Icons.Outlined.Search,
                        Modifier.padding(top = 36.dp)
                    )
                }
            else -> {
                item {
                    Text(
                        "${episodes.itemCount} episodes",
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 3.dp),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                items(
                    count = episodes.itemCount,
                    key = episodes.itemKey { it.id }
                ) { index ->
                    val episode = episodes[index]
                    if (episode != null) {
                        val seasonCode = episode.code.substringBefore('E')
                        val previousSeason = if (index > 0) episodes[index - 1]?.code?.substringBefore('E') else null
                        val seasonWatched = episodes.itemSnapshotList.items.count {
                            it.code.substringBefore('E') == seasonCode && it.id in watchedIds
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (index == 0 || seasonCode != previousSeason) {
                                SeasonHeader(seasonCode, seasonWatched)
                            }
                            EpisodeCard(
                                episode = episode,
                                watched = episode.id in watchedIds,
                                onWatchedToggle = { toggleWatched(episode.id) },
                                onClick = { onEpisodeClick(episode.id) }
                            )
                        }
                    }
                }
                if (episodes.loadState.append is LoadState.Loading) {
                    item { LoadingState("Loading more episodes…", Modifier.padding(12.dp)) }
                }
                if (episodes.loadState.append is LoadState.Error) {
                    item { ErrorState("More episodes couldn't be loaded.", episodes::retry, Modifier.padding(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SeasonHeader(seasonCode: String, watchedCount: Int) {
    val seasonNumber = seasonCode.removePrefix("S").toIntOrNull()
    val total = seasonEpisodeTotals[seasonCode]
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            seasonNumber?.let { "SEASON $it" } ?: seasonCode,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            if (total != null) "$watchedCount/$total watched" else "$watchedCount watched",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

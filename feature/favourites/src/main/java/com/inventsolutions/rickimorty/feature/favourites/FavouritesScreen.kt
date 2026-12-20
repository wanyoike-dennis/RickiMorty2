package com.inventsolutions.rickimorty.feature.favourites

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.PortalSearchField
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import kotlinx.coroutines.launch

private enum class SavedFilter { ALL, CHARACTERS, LOCATIONS, EPISODES }

@Composable
fun FavouritesScreen(
    modifier: Modifier = Modifier,
    onCharacterClick: (Int) -> Unit = {},
    onLocationClick: (Int) -> Unit = {},
    onEpisodeClick: (Int) -> Unit = {},
    viewModel: FavouritesViewModel
) {
    val savedItems by viewModel.savedItems.collectAsState()
    val allSavedItems by viewModel.allSavedItems.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    var selectedFilter by remember { mutableStateOf(SavedFilter.ALL) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val searchAvailable = allSavedItems.size >= 6

    LaunchedEffect(searchAvailable) {
        if (!searchAvailable && searchText.isNotBlank()) viewModel.updateSearch("")
    }

    val filteredItems = savedItems.filter { item ->
        when (selectedFilter) {
            SavedFilter.ALL -> true
            SavedFilter.CHARACTERS -> item.type == SavedItemType.CHARACTER
            SavedFilter.LOCATIONS -> item.type == SavedItemType.LOCATION
            SavedFilter.EPISODES -> item.type == SavedItemType.EPISODE
        }
    }
    val characterCount = allSavedItems.count { it.type == SavedItemType.CHARACTER }
    val locationCount = allSavedItems.count { it.type == SavedItemType.LOCATION }
    val episodeCount = allSavedItems.count { it.type == SavedItemType.EPISODE }
    val showTypeLabel = selectedFilter == SavedFilter.ALL && listOf(characterCount, locationCount, episodeCount).count { it > 0 } > 1

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { scaffoldPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(scaffoldPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Your collection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            if (searchAvailable) {
                item {
                    PortalSearchField(
                        value = searchText,
                        onValueChange = viewModel::updateSearch,
                        placeholder = "Search saved items",
                        label = "Search saved items"
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == SavedFilter.ALL,
                        onClick = { selectedFilter = SavedFilter.ALL },
                        label = { Text("All · ${allSavedItems.size}") }
                    )
                    FilterChip(
                        selected = selectedFilter == SavedFilter.CHARACTERS,
                        onClick = { selectedFilter = SavedFilter.CHARACTERS },
                        label = { Text("Characters · $characterCount") }
                    )
                    FilterChip(
                        selected = selectedFilter == SavedFilter.LOCATIONS,
                        onClick = { selectedFilter = SavedFilter.LOCATIONS },
                        label = { Text("Locations · $locationCount") }
                    )
                    FilterChip(selected = selectedFilter == SavedFilter.EPISODES, onClick = { selectedFilter = SavedFilter.EPISODES }, label = { Text("Episodes · $episodeCount") })
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    EmptyState(
                        title = when {
                            allSavedItems.isEmpty() -> "Your collection is empty"
                            searchAvailable && searchText.isNotBlank() -> "No saved items match"
                            selectedFilter == SavedFilter.CHARACTERS -> "No saved characters"
                            selectedFilter == SavedFilter.LOCATIONS -> "No saved locations"
                            selectedFilter == SavedFilter.EPISODES -> "No saved episodes"
                            else -> "No saved items match"
                        },
                        message = when {
                            allSavedItems.isEmpty() -> "Save characters, locations, and episodes to find them here."
                            searchAvailable && searchText.isNotBlank() -> "Try another search term."
                            else -> "Try another collection filter."
                        },
                        icon = Icons.Outlined.FavoriteBorder,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(filteredItems, key = { "${it.type.name}-${it.id}" }) { item ->
                    SavedItemCard(
                        item = item,
                        showTypeLabel = showTypeLabel,
                        onClick = {
                            when (item.type) {
                                SavedItemType.CHARACTER -> onCharacterClick(item.id)
                                SavedItemType.LOCATION -> onLocationClick(item.id)
                                SavedItemType.EPISODE -> onEpisodeClick(item.id)
                            }
                        },
                        onRemove = {
                            viewModel.remove(item)
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Removed ${item.title}",
                                    actionLabel = "Undo",
                                    withDismissAction = true
                                )
                                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                    viewModel.restore(item)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

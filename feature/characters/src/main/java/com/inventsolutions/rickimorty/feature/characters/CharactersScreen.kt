package com.inventsolutions.rickimorty.feature.characters

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.ErrorState
import com.inventsolutions.rickimorty.core.designsystem.component.LoadingState
import com.inventsolutions.rickimorty.core.designsystem.component.PortalSearchField
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader

@Composable
fun CharactersScreen(
    modifier: Modifier = Modifier,
    onCharacterClick: (Int) -> Unit = {},
    viewModel: CharactersViewModel = hiltViewModel()
) {
    val filters by viewModel.filters.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val characters = viewModel.characters.collectAsLazyPagingItems()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader("Character explorer", "Search the known multiverse and narrow your discovery.")
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            PortalSearchField(searchText, viewModel::updateSearch, "Search by character name")
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            FilterRow("Status", listOf("All", "Alive", "Dead", "Unknown"), filters.status ?: "All") {
                viewModel.updateStatus(it.takeUnless { value -> value == "All" })
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            FilterRow("Species", listOf("All", "Human", "Alien"), filters.species ?: "All") {
                viewModel.updateSpecies(it.takeUnless { value -> value == "All" })
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            FilterRow("Gender", listOf("All", "Female", "Male", "Genderless", "Unknown"), filters.gender ?: "All") {
                viewModel.updateGender(it.takeUnless { value -> value == "All" })
            }
        }

        if (characters.loadState.refresh is LoadState.Loading && characters.itemCount == 0) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LoadingState("Fetching characters…", Modifier.padding(top = 48.dp))
            }
        } else if (characters.loadState.refresh is LoadState.Error && characters.itemCount == 0) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ErrorState(
                    message = "We couldn't reach the character database. Check your connection and try again.",
                    onRetry = characters::retry,
                    modifier = Modifier.padding(top = 36.dp)
                )
            }
        } else if (characters.itemCount == 0 && characters.loadState.refresh is LoadState.NotLoading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = "No characters found",
                    message = "Try another name or change your filters.",
                    icon = Icons.Outlined.PersonSearch,
                    modifier = Modifier.padding(top = 42.dp)
                )
            }
        } else {
            items(count = characters.itemCount, key = { index -> characters[index]?.id ?: index }) { index ->
                characters[index]?.let { character ->
                    CharacterCard(character, onClick = { onCharacterClick(character.id) })
                }
            }
            if (characters.loadState.append is LoadState.Loading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadingState("Loading more characters…", Modifier.padding(12.dp))
                }
            }
            if (characters.loadState.append is LoadState.Error) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ErrorState("More characters couldn't be loaded.", characters::retry, Modifier.padding(12.dp))
                }
            }
        }
    }
}

@Composable
private fun FilterRow(title: String, options: List<String>, selected: String, onSelected: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selected.equals(option, ignoreCase = true),
                    onClick = { onSelected(option) },
                    label = { Text(option) }
                )
            }
        }
    }
}
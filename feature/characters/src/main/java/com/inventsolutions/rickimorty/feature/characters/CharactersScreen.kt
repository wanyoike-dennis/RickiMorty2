package com.inventsolutions.rickimorty.feature.characters

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.inventsolutions.rickimorty.core.designsystem.component.CachedDataNotice
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.ErrorState
import com.inventsolutions.rickimorty.core.designsystem.component.LoadingState
import com.inventsolutions.rickimorty.core.designsystem.component.PortalSearchField
import com.inventsolutions.rickimorty.domain.model.CharacterFilters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersScreen(
    modifier: Modifier = Modifier,
    onCharacterClick: (Int) -> Unit = {},
    viewModel: CharactersViewModel = hiltViewModel()
) {
    val filters by viewModel.filters.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val characters = viewModel.characters.collectAsLazyPagingItems()
    val savedCharacterIds by viewModel.savedCharacterIds.collectAsState()
    var showFilters by remember { mutableStateOf(false) }
    var speciesQuery by remember { mutableStateOf("") }
    val activeCriteriaCount = listOf(filters.status, filters.species, filters.gender).count { it != null }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { ExplorerHeader() }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    PortalSearchField(
                        value = searchText,
                        onValueChange = viewModel::updateSearch,
                        placeholder = "Find a life-form by name",
                        label = "Search characters"
                    )
                }
                Surface(
                    modifier = Modifier.clickable { showFilters = true },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 15.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.FilterList, contentDescription = "Open filters")
                        Text("Filter", style = MaterialTheme.typography.labelLarge)
                        if (activeCriteriaCount > 0) Badge { Text(activeCriteriaCount.toString()) }
                    }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            QuickFilterRow(
                filters = filters,
                onStatusSelected = viewModel::updateStatus,
                onSpeciesSelected = viewModel::updateSpecies,
                onMore = { showFilters = true }
            )
        }

        if (characters.loadState.refresh is LoadState.Error && characters.itemCount > 0) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CachedDataNotice(characters::retry)
            }
        }

        if (characters.loadState.refresh is LoadState.Loading && characters.itemCount == 0) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LoadingState("Scanning dimensional signatures…", Modifier.padding(top = 42.dp))
            }
        } else if (characters.loadState.refresh is LoadState.Error && characters.itemCount == 0) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ErrorState(
                    message = "The character archive is out of reach. Check your connection and try again.",
                    onRetry = characters::retry,
                    modifier = Modifier.padding(top = 32.dp)
                )
            }
        } else if (characters.itemCount == 0 && characters.loadState.refresh is LoadState.NotLoading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = "No life-forms detected",
                    message = "Try another name or reset one of the field filters.",
                    icon = Icons.Outlined.Search,
                    modifier = Modifier.padding(top = 36.dp)
                )
            }
        } else {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 0.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "KNOWN RESIDENTS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Showing ${characters.itemCount} of 826",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(count = characters.itemCount, key = characters.itemKey { it.id }) { index ->
                characters[index]?.let { character ->
                    CharacterCard(
                        character = character,
                        onClick = { onCharacterClick(character.id) },
                        isSaved = character.id in savedCharacterIds,
                        onFavoriteClick = { viewModel.toggleSaved(character) }
                    )
                }
            }
            if (characters.loadState.append is LoadState.Loading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadingState("Opening another portal…", Modifier.padding(12.dp))
                }
            }
            if (characters.loadState.append is LoadState.Error) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ErrorState("More residents couldn't be loaded.", characters::retry, Modifier.padding(12.dp))
                }
            }
        }
    }

    if (showFilters) {
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text("Filter characters", style = MaterialTheme.typography.titleLarge)
                    if (activeCriteriaCount > 0 || searchText.isNotBlank()) {
                        androidx.compose.material3.TextButton(onClick = viewModel::clearFilters) {
                            Text("Clear all")
                        }
                    }
                }
                FilterRow("STATUS", listOf("Alive", "Dead", "Unknown"), filters.status.orEmpty()) {
                    viewModel.updateStatus(it.takeUnless { value -> value.isBlank() })
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SPECIES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = speciesQuery, onValueChange = { speciesQuery = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search species") })
                    val speciesOptions = listOf("Human", "Alien", "Humanoid", "Robot", "Mythological", "Cronenberg", "Animal", "Poopybutthole", "Unknown").filter { it.contains(speciesQuery, ignoreCase = true) }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        speciesOptions.forEach { option -> FilterChip(selected = filters.species.equals(option, true), onClick = { viewModel.updateSpecies(if (filters.species.equals(option, true)) null else option) }, label = { Text(option) }) }
                    }
                }
                FilterRow("GENDER", listOf("Female", "Male", "Genderless", "Unknown"), filters.gender.orEmpty()) {
                    viewModel.updateGender(it.takeUnless { value -> value.isBlank() })
                }
            }
        }
    }
}

@Composable
private fun ExplorerHeader() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF282044), Color(0xFF192A3B), Color(0xFF12352F))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                "CHARACTER ARCHIVE",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFF6F2FF),
                fontWeight = FontWeight.Bold
            )
            Text(
                "Explore the residents of the multiverse.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD0C9E5)
            )
        }
    }
}

@Composable
private fun QuickFilterRow(
    filters: CharacterFilters,
    onStatusSelected: (String?) -> Unit,
    onSpeciesSelected: (String?) -> Unit,
    onMore: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("Alive", "Dead", "Human", "Alien").forEach { option ->
            val selected = when (option) {
                "Alive", "Dead" -> filters.status.equals(option, true)
                else -> filters.species.equals(option, true)
            }
            FilterChip(
                selected = selected,
                onClick = {
                    if (option == "Alive" || option == "Dead") {
                        onStatusSelected(if (selected) null else option)
                    } else {
                        onSpeciesSelected(if (selected) null else option)
                    }
                },
                label = { Text(option) }
            )
        }
        FilterChip(selected = false, onClick = onMore, label = { Text("More") })
    }
}

@Composable
private fun FilterRow(
    title: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selected.equals(option, ignoreCase = true),
                    onClick = { onSelected(if (selected.equals(option, true)) "" else option) },
                    label = { Text(option) }
                )
            }
        }
    }
}

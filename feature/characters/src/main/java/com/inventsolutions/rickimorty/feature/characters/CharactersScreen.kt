package com.inventsolutions.rickimorty.feature.characters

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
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
import com.inventsolutions.rickimorty.domain.model.CharacterFilters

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
    val activeFilterCount = listOf(
        searchText.isNotBlank(),
        filters.status != null,
        filters.species != null,
        filters.gender != null
    ).count { it }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ExplorerHeader()
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            PortalSearchField(
                value = searchText,
                onValueChange = viewModel::updateSearch,
                placeholder = "Find a life-form by name",
                label = "Search characters"
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            FilterPanel(
                filters = filters,
                onStatusSelected = { viewModel.updateStatus(it) },
                onSpeciesSelected = { viewModel.updateSpecies(it) },
                onGenderSelected = { viewModel.updateGender(it) },
                activeFilterCount = activeFilterCount,
                onClear = viewModel::clearFilters
            )
        }

        if (characters.loadState.refresh is LoadState.Error && characters.itemCount > 0) {\n            item(span = { GridItemSpan(maxLineSpan) }) {\n                CachedDataNotice(characters::retry)\n            }\n        }\n\n        if (characters.loadState.refresh is LoadState.Loading && characters.itemCount == 0) {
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
                        "${characters.itemCount} loaded",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(count = characters.itemCount, key = { index -> characters[index]?.id ?: index }) { index ->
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
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                "INTERDIMENSIONAL FIELD GUIDE  /  001",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFB7F36B),
                fontWeight = FontWeight.Bold
            )
            Text(
                "WHO'S OUT THERE?",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFF6F2FF),
                fontWeight = FontWeight.Black
            )
            Text(
                "Browse the strange, the familiar and everything in between.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD0C9E5)
            )
            Text(
                "CLASSIFICATION SYSTEM  •  ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF69E6C1),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FilterPanel(
    filters: CharacterFilters,
    onStatusSelected: (String?) -> Unit,
    onSpeciesSelected: (String?) -> Unit,
    onGenderSelected: (String?) -> Unit,
    activeFilterCount: Int,
    onClear: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(
                    "NARROW YOUR SEARCH",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                if (activeFilterCount > 0) {
                    androidx.compose.material3.TextButton(onClick = onClear) {
                        Text("Clear all ($activeFilterCount)")
                    }
                } else {
                    Text(
                        "FILTERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            FilterRow("STATUS", listOf("All", "Alive", "Dead", "Unknown"), filters.status ?: "All") {
                onStatusSelected(it.takeUnless { value -> value == "All" })
            }
            FilterRow("SPECIES", listOf("All", "Human", "Alien"), filters.species ?: "All") {
                onSpeciesSelected(it.takeUnless { value -> value == "All" })
            }
            FilterRow("GENDER", listOf("All", "Female", "Male", "Genderless", "Unknown"), filters.gender ?: "All") {
                onGenderSelected(it.takeUnless { value -> value == "All" })
            }
        }
    }
}

@Composable
private fun FilterRow(
    title: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selected.equals(option, ignoreCase = true),
                    onClick = { onSelected(option) },
                    label = { Text(option, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected.equals(option, ignoreCase = true),
                        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                )
            }
        }
    }
}

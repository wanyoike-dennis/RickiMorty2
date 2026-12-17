package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

@Composable
fun LocationsScreen(
    modifier: Modifier = Modifier,
    onLocationClick: (Int) -> Unit = {},
    viewModel: LocationsViewModel = hiltViewModel()
) {
    val searchText by viewModel.searchText.collectAsState()
    val typeText by viewModel.typeText.collectAsState()
    val dimensionText by viewModel.dimensionText.collectAsState()
    val locations = viewModel.locations.collectAsLazyPagingItems()
    val savedLocationIds by viewModel.savedLocationIds.collectAsState()
    val activeFilterCount = listOf(
        searchText.isNotBlank(),
        typeText.isNotBlank(),
        dimensionText.isNotBlank()
    ).count { it }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent
            ) {
                Column(
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            listOf(Color(0xFF193C45), Color(0xFF202344), Color(0xFF35234A))
                        )
                    ).padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "DIMENSIONAL ATLAS  /  002",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF69E6C1),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "WORLDS WITHOUT LIMITS.",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF6F2FF),
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "From familiar suburbs to places that should not exist.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFD0C9E5)
                    )
                    Text(
                        "COORDINATE SCANNER  •  LIVE ARCHIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFD166)
                    )
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            PortalSearchField(
                value = searchText,
                onValueChange = viewModel::updateSearch,
                placeholder = "Search worlds and locations",
                label = "Search locations"
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            "REFINE YOUR COORDINATES",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeFilterCount > 0) {
                            androidx.compose.material3.TextButton(onClick = viewModel::clearFilters) {
                                Text("Clear all ($activeFilterCount)")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = typeText,
                        onValueChange = viewModel::updateType,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Location type") },
                        placeholder = { Text("e.g. Space") },
                        supportingText = { Text("Partial, case-insensitive match") }
                    )
                    OutlinedTextField(
                        value = dimensionText,
                        onValueChange = viewModel::updateDimension,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Dimension") },
                        placeholder = { Text("e.g. C-137") },
                        supportingText = { Text("Partial, case-insensitive match") }
                    )
                }
            }
        }

        if (locations.loadState.refresh is LoadState.Error && locations.itemCount > 0) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CachedDataNotice(locations::retry)
            }
        }
        when {
            locations.loadState.refresh is LoadState.Loading && locations.itemCount == 0 -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadingState("Scanning dimensions…", Modifier.padding(top = 42.dp))
                }
            }
            locations.loadState.refresh is LoadState.Error && locations.itemCount == 0 -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ErrorState(
                        message = "We couldn't reach the location archive. Check your connection and try again.",
                        onRetry = locations::retry,
                        modifier = Modifier.padding(top = 32.dp)
                    )
                }
            }
            locations.itemCount == 0 && locations.loadState.refresh is LoadState.NotLoading -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        title = "No locations found",
                        message = "Try a different name, type or dimension.",
                        icon = Icons.Outlined.Public,
                        modifier = Modifier.padding(top = 36.dp)
                    )
                }
            }
            else -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "KNOWN COORDINATES  •  ${locations.itemCount} LOADED",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                items(count = locations.itemCount, key = { index -> locations[index]?.id ?: index }) { index ->
                    locations[index]?.let { location ->
                        LocationCard(
                            location = location,
                            onClick = { onLocationClick(location.id) },
                            isSaved = location.id in savedLocationIds,
                            onFavoriteClick = { viewModel.toggleSaved(location) }
                        )
                    }
                }
                if (locations.loadState.append is LoadState.Loading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadingState("Loading more locations…", Modifier.padding(12.dp))
                    }
                }
                if (locations.loadState.append is LoadState.Error) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ErrorState("More locations couldn't be loaded.", locations::retry, Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}

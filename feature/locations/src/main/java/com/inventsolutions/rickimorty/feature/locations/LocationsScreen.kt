package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
fun LocationsScreen(
    modifier: Modifier = Modifier,
    onLocationClick: (Int) -> Unit = {},
    viewModel: LocationsViewModel = hiltViewModel()
) {
    val searchText by viewModel.searchText.collectAsState()
    val typeText by viewModel.typeText.collectAsState()
    val dimensionText by viewModel.dimensionText.collectAsState()
    val locations = viewModel.locations.collectAsLazyPagingItems()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = "Location archive",
                subtitle = "Explore worlds, dimensions and the lifeforms that call them home."
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            PortalSearchField(
                value = searchText,
                onValueChange = viewModel::updateSearch,
                placeholder = "Search location names"
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Refine your coordinates",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = typeText,
                        onValueChange = viewModel::updateType,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Type") },
                        placeholder = { Text("e.g. Planet") }
                    )
                    OutlinedTextField(
                        value = dimensionText,
                        onValueChange = viewModel::updateDimension,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Dimension") },
                        placeholder = { Text("e.g. C-137") }
                    )
                }
            }
        }

        when {
            locations.loadState.refresh is LoadState.Loading && locations.itemCount == 0 -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadingState("Scanning dimensions…", Modifier.padding(top = 48.dp))
                }
            }
            locations.loadState.refresh is LoadState.Error && locations.itemCount == 0 -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ErrorState(
                        message = "We couldn't reach the location archive. Check your connection and try again.",
                        onRetry = locations::retry,
                        modifier = Modifier.padding(top = 36.dp)
                    )
                }
            }
            locations.itemCount == 0 && locations.loadState.refresh is LoadState.NotLoading -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        title = "No locations found",
                        message = "Try a different name, type or dimension.",
                        icon = Icons.Outlined.Public,
                        modifier = Modifier.padding(top = 42.dp)
                    )
                }
            }
            else -> {
                items(count = locations.itemCount, key = { index -> locations[index]?.id ?: index }) { index ->
                    locations[index]?.let { location ->
                        LocationCard(location, onClick = { onLocationClick(location.id) })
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

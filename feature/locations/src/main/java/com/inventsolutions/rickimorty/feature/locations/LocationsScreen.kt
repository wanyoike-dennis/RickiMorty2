package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import kotlinx.coroutines.launch

private val commonLocationTypes = listOf("Planet", "Space station", "Microverse", "TV", "Resort")
private val commonDimensions = listOf("Dimension C-137", "Replacement Dimension")

@OptIn(ExperimentalMaterial3Api::class)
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
    var showFilters by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val activeFilterCount = listOf(typeText.isNotBlank(), dimensionText.isNotBlank()).count { it }

    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PortalSearchField(
                value = searchText,
                onValueChange = viewModel::updateSearch,
                modifier = Modifier.weight(1f),
                placeholder = "Search locations",
                label = "Search locations"
            )
            IconButton(onClick = { showFilters = true }) {
                androidx.compose.material3.BadgedBox(
                    badge = {
                        if (activeFilterCount > 0) {
                            androidx.compose.material3.Badge { Text(activeFilterCount.toString()) }
                        }
                    }
                ) {
                    Icon(Icons.Outlined.FilterList, contentDescription = "Filter locations")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (locations.loadState.refresh is LoadState.Error && locations.itemCount > 0) {
                item { CachedDataNotice(locations::retry) }
            }
            when {
                locations.loadState.refresh is LoadState.Loading && locations.itemCount == 0 -> {
                    item { LoadingState("Scanning dimensions…", Modifier.padding(top = 42.dp)) }
                }
                locations.loadState.refresh is LoadState.Error && locations.itemCount == 0 -> {
                    item {
                        ErrorState(
                            message = "We couldn't reach the location archive. Check your connection and try again.",
                            onRetry = locations::retry,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }
                }
                locations.itemCount == 0 && locations.loadState.refresh is LoadState.NotLoading -> {
                    item {
                        EmptyState(
                            title = "No locations found",
                            message = "Try another name or adjust your filters.",
                            icon = Icons.Outlined.Public,
                            modifier = Modifier.padding(top = 36.dp)
                        )
                    }
                }
                else -> {
                    item {
                        Text(
                            text = if (locations.itemCount == 1) "1 location" else "${locations.itemCount} locations",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(count = locations.itemCount, key = locations.itemKey { it.id }) { index ->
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
                        item { LoadingState("Loading more locations…", Modifier.padding(12.dp)) }
                    }
                    if (locations.loadState.append is LoadState.Error) {
                        item {
                            ErrorState("More locations couldn't be loaded.", locations::retry, Modifier.padding(12.dp))
                        }
                    }
                }
            }
        }
    }

    if (showFilters) {
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Filter locations", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Narrow the archive by type or dimension.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = viewModel::clearRefinements) { Text("Clear all") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("LOCATION TYPE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    commonLocationTypes.chunked(3).forEach { group ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            group.forEach { type ->
                                FilterChip(
                                    selected = typeText.equals(type, ignoreCase = true),
                                    onClick = { viewModel.updateType(if (typeText.equals(type, true)) "" else type) },
                                    label = { Text(type) }
                                )
                            }
                        }
                    }
                }
                Text("DIMENSION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    commonDimensions.forEach { dimension ->
                        FilterChip(
                            selected = dimensionText.equals(dimension, ignoreCase = true),
                            onClick = {
                                viewModel.updateDimension(if (dimensionText.equals(dimension, true)) "" else dimension)
                            },
                            label = { Text(dimension) }
                        )
                    }
                }
                Text(
                    "You can also enter a custom value below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = typeText.takeIf { value -> commonLocationTypes.none { it.equals(value, true) } }.orEmpty(),
                    onValueChange = viewModel::updateType,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Custom location type") }
                )
                OutlinedTextField(
                    value = dimensionText.takeIf { value -> commonDimensions.none { it.equals(value, true) } }.orEmpty(),
                    onValueChange = viewModel::updateDimension,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Custom dimension") }
                )
                androidx.compose.material3.Button(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            showFilters = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Apply filters") }
            }
        }
    }
}

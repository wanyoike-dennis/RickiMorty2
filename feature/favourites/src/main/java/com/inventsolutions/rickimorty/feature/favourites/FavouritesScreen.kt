package com.inventsolutions.rickimorty.feature.favourites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.PortalSearchField
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader
import com.inventsolutions.rickimorty.domain.model.SavedItemType

@Composable
fun FavouritesScreen(
    modifier: Modifier = Modifier,
    onCharacterClick: (Int) -> Unit = {},
    onLocationClick: (Int) -> Unit = {},
    viewModel: FavouritesViewModel = hiltViewModel()
) {
    val savedItems by viewModel.savedItems.collectAsState()
    val searchText by viewModel.searchText.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent
            ) {
                Column(
                    modifier = Modifier.background(
                        Brush.linearGradient(listOf(Color(0xFF45243D), Color(0xFF29213F), Color(0xFF17383A)))
                    ).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("PERSONAL MULTIVERSE INDEX  /  004", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFF9BCB), fontWeight = FontWeight.Bold)
                    Text("KEEP YOUR\nFAVORITE WEIRDOS.", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFF6F2FF), fontWeight = FontWeight.Black)
                    Text("Your saved characters and locations, stored on this device and ready to revisit offline.", style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD0C9E5))
                    Text("${savedItems.size} SAVED RECORDS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF69E6C1))
                }
            }
        }
        item {
            PortalSearchField(
                value = searchText,
                onValueChange = viewModel::updateSearch,
                placeholder = "Search your saved universe",
                label = "Search saved items"
            )
        }
        item {
            SectionHeader("Saved across dimensions", "Select a record to reopen it, or remove it from your collection.")
        }
        if (savedItems.isEmpty()) {
            item {
                EmptyState(
                    title = if (searchText.isBlank()) "Your index is empty" else "No saved records match",
                    message = if (searchText.isBlank()) "Save a character or location using the heart icon to build your collection." else "Try another search term.",
                    icon = Icons.Outlined.FavoriteBorder,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(savedItems, key = { "${it.type.name}-${it.id}" }) { item ->
                SavedItemCard(
                    item = item,
                    onClick = {
                        when (item.type) {
                            SavedItemType.CHARACTER -> onCharacterClick(item.id)
                            SavedItemType.LOCATION -> onLocationClick(item.id)
                        }
                    },
                    onRemove = { viewModel.remove(item) }
                )
            }
        }
    }
}
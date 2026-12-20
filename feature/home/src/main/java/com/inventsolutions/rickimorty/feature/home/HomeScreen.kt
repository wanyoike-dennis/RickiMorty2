package com.inventsolutions.rickimorty.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.domain.model.CatalogStats
import com.inventsolutions.rickimorty.domain.model.DiscoveryType

@Composable
fun HomeScreen(
    onExploreCharacters: () -> Unit,
    onExploreLocations: () -> Unit,
    onExploreEpisodes: () -> Unit,
    onDiscoveryClick: (DiscoveryType, Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val recentlyViewed by viewModel.recentlyViewed.collectAsState()
    val randomDiscoveryState by viewModel.randomDiscoveryState.collectAsState()
    val catalogStats by viewModel.catalogStats.collectAsState()
    val featured by viewModel.featuredCharacter.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                FeaturedSpotlight(
                    imageUrl = featured?.imageUrl.orEmpty(),
                    title = featured?.title ?: "Your next discovery awaits",
                    subtitle = featured?.subtitle ?: "A new face from somewhere in the multiverse.",
                    onExplore = {
                        featured?.let { onDiscoveryClick(it.type, it.id) } ?: onExploreCharacters()
                    },
                    onSurprise = viewModel::discoverRandom
                )
            }
            item {
                CatalogStatsRow(
                    stats = catalogStats,
                    onCharacters = onExploreCharacters,
                    onLocations = onExploreLocations,
                    onEpisodes = onExploreEpisodes
                )
            }
            item {
                HomeDiscoverySection(
                    recentlyViewed = recentlyViewed,
                    randomState = randomDiscoveryState,
                    onDiscoverRandom = viewModel::discoverRandom,
                    onRetryRandom = viewModel::discoverRandom,
                    onDiscoveryClick = onDiscoveryClick
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "RICKIMORTY 2.0  •  UNOFFICIAL FAN EXPERIENCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedSpotlight(
    imageUrl: String,
    title: String,
    subtitle: String,
    onExplore: () -> Unit,
    onSurprise: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF28213B), Color(0xFF11101B), Color(0xFF14231B))
                )
            )
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xF00B0A12),
                        Color(0xC80B0A12),
                        Color(0x550B0A12),
                        Color(0x220B0A12)
                    )
                )
            )
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xCC0B0A12))
                )
            )
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(7.dp).clip(CircleShape)
                        .background(Color(0xFFB7F36B))
                )
                Text(
                    "  DAILY MULTIVERSE SPOTLIGHT",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFB7F36B),
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(0.82f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD8D3E0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Button(
                        onClick = onExplore,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB7F36B),
                            contentColor = Color(0xFF10120D)
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Text("Explore", fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        onClick = onSurprise,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Casino, contentDescription = null, modifier = Modifier.size(17.dp))
                            Text("Surprise me", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogStatsRow(
    stats: CatalogStats?,
    onCharacters: () -> Unit,
    onLocations: () -> Unit,
    onEpisodes: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("THE MULTIVERSE AT A GLANCE", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Face,
                count = stats?.characters,
                label = "Characters",
                onClick = onCharacters
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Public,
                count = stats?.locations,
                label = "Locations",
                onClick = onLocations
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.VideoLibrary,
                count = stats?.episodes,
                label = "Episodes",
                onClick = onEpisodes
            )
        }
    }
}

@Composable
private fun StatTile(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int?,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp))
            Text(
                count?.toString() ?: "—",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(label, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

package com.inventsolutions.rickimorty.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader
import com.inventsolutions.rickimorty.domain.model.DiscoveryItem
import com.inventsolutions.rickimorty.domain.model.DiscoveryType
import com.inventsolutions.rickimorty.domain.model.RecentlyViewed
import com.inventsolutions.rickimorty.domain.model.RecentlyViewedType

@Composable
fun HomeDiscoverySection(
    recentlyViewed: List<RecentlyViewed>,
    randomState: RandomDiscoveryState,
    onDiscoverRandom: () -> Unit,
    onRetryRandom: () -> Unit,
    onDiscoveryClick: (DiscoveryType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("Recently explored", "Pick up where your last trip left off.")
            if (recentlyViewed.isEmpty()) {
                val starters = listOf(
                    StarterDestination(DiscoveryType.CHARACTER, 1, "Rick Sanchez", "ALIVE  ·  SCIENTIST"),
                    StarterDestination(DiscoveryType.LOCATION, 3, "Citadel of Ricks", "EARTH C-137"),
                    StarterDestination(DiscoveryType.EPISODE, 1, "Pilot", "S01E01  ·  EPISODE")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(starters, key = { "${it.type.name}-${it.id}" }) { starter ->
                        StarterDiscoveryCard(starter) { onDiscoveryClick(starter.type, starter.id) }
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recentlyViewed, key = { "${it.type.name}-${it.id}" }) { item ->
                        RecentlyViewedCard(item) {
                            val type = when (item.type) {
                                RecentlyViewedType.CHARACTER -> DiscoveryType.CHARACTER
                                RecentlyViewedType.LOCATION -> DiscoveryType.LOCATION
                                RecentlyViewedType.EPISODE -> DiscoveryType.EPISODE
                            }
                            onDiscoveryClick(type, item.id)
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(
                    enabled = randomState !is RandomDiscoveryState.Loading,
                    onClick = onDiscoverRandom
                ),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 19.dp, vertical = 19.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.Casino, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Text(
                        "Jump to a random dimension",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall
                    )
                    when (randomState) {
                        RandomDiscoveryState.Loading -> CircularProgressIndicator(
                            modifier = Modifier.size(23.dp), strokeWidth = 2.dp
                        )
                        is RandomDiscoveryState.Error -> TextButton(onClick = onRetryRandom) {
                            Text("Retry")
                        }
                        else -> Text("↗", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
            when (val state = randomState) {
                is RandomDiscoveryState.Error -> Text(
                    state.message, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
                is RandomDiscoveryState.Success -> RandomDiscoveryCard(state.item) {
                    onDiscoveryClick(state.item.type, state.item.id)
                }
                RandomDiscoveryState.Idle, RandomDiscoveryState.Loading -> Unit
            }
        }
    }
}

@Composable
private fun RandomDiscoveryCard(item: DiscoveryItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (item.imageUrl.isNotBlank()) {
                AsyncImage(model = item.imageUrl, contentDescription = item.title,
                    modifier = Modifier.size(76.dp).clip(RoundedCornerShape(14.dp)))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.type.name, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary)
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                Text(item.subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("OPEN", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun RecentlyViewedCard(item: RecentlyViewed, onClick: () -> Unit) {
    Card(
        modifier = Modifier.size(width = 220.dp, height = 190.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (item.imageUrl.isNotBlank()) {
                AsyncImage(model = item.imageUrl, contentDescription = item.title,
                    modifier = Modifier.size(width = 78.dp, height = 84.dp)
                        .clip(RoundedCornerShape(11.dp)))
            } else {
                Text(
                    when (item.type) {
                        RecentlyViewedType.CHARACTER -> "CHARACTER"
                        RecentlyViewedType.LOCATION -> "LOCATION"
                        RecentlyViewedType.EPISODE -> "EPISODE"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                item.subtitle.ifBlank { item.type.name },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private data class StarterDestination(
    val type: DiscoveryType,
    val id: Int,
    val title: String,
    val subtitle: String
)

@Composable
private fun StarterDiscoveryCard(item: StarterDestination, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(220.dp).height(150.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(item.subtitle, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary, maxLines = 1)
            Text(item.title, style = MaterialTheme.typography.titleLarge, maxLines = 2)
            Text("EXPLORE  →", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

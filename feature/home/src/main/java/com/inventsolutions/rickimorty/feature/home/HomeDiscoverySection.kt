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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.core.designsystem.component.PortalCard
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
        PortalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "PORTAL RANDOMIZER",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text("Surprise me", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Let the multiverse choose your next discovery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    when (randomState) {
                        RandomDiscoveryState.Idle -> TextButton(
                            onClick = onDiscoverRandom,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Text("SURPRISE ME  →")
                        }
                        RandomDiscoveryState.Loading -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Text("Scanning…", style = MaterialTheme.typography.labelMedium)
                        }
                        is RandomDiscoveryState.Error -> TextButton(
                            onClick = onRetryRandom,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Text("RETRY  →")
                        }
                        is RandomDiscoveryState.Success -> TextButton(
                            onClick = onDiscoverRandom,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Text("ROLL AGAIN  →")
                        }
                    }
                }

                when (val state = randomState) {
                    is RandomDiscoveryState.Error -> Text(
                        state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    is RandomDiscoveryState.Success -> RandomDiscoveryCard(state.item) {
                        onDiscoveryClick(state.item.type, state.item.id)
                    }
                    RandomDiscoveryState.Idle, RandomDiscoveryState.Loading -> Unit
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("Recently explored", "Your last stops across the multiverse.")
            if (recentlyViewed.isEmpty()) {
                val starters = listOf(
                    StarterDestination(DiscoveryType.CHARACTER, 1, "Rick Sanchez", "The smartest man in the room"),
                    StarterDestination(DiscoveryType.LOCATION, 3, "Citadel of Ricks", "A city of infinite Ricks"),
                    StarterDestination(DiscoveryType.EPISODE, 1, "Pilot · S01E01", "Where it all begins")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(starters, key = { "${it.type.name}-${it.id}" }) { starter ->
                        StarterDiscoveryCard(starter) {
                            onDiscoveryClick(starter.type, starter.id)
                        }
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
    }
}

@Composable
private fun RandomDiscoveryCard(item: DiscoveryItem, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (item.imageUrl.isNotBlank()) {
                AsyncImage(model = item.imageUrl, contentDescription = item.title,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.type.name, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary)
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                Text(item.subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("OPEN FILE  →", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun RecentlyViewedCard(item: RecentlyViewed, onClick: () -> Unit) {
    Card(modifier = Modifier.size(width = 180.dp, height = 142.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            if (item.imageUrl.isNotBlank()) {
                AsyncImage(model = item.imageUrl, contentDescription = item.title,
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)))
            } else {
                Text(when (item.type) {
                    RecentlyViewedType.CHARACTER -> "👽"
                    RecentlyViewedType.LOCATION -> "🪐"
                    RecentlyViewedType.EPISODE -> "📼"
                }, style = MaterialTheme.typography.headlineSmall)
            }
            Text(item.type.name, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary)
            Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(item.subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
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
        modifier = Modifier
            .width(172.dp)
            .height(132.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp, pressedElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                "START HERE  /  ${item.type.name}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                item.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2
            )
            Text(
                item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

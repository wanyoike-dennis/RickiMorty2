package com.inventsolutions.rickimorty.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.inventsolutions.rickimorty.domain.model.DiscoveryType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.PortalCard
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader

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
    LazyColumn(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            HeroPortal(onExploreCharacters = onExploreCharacters)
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
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "CHOOSE YOUR ADVENTURE",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                SectionHeader(
                    title = "Where to, traveler?",
                    subtitle = "Three ways to get gloriously lost in the multiverse."
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LaunchCard(
                    modifier = Modifier.weight(1f),
                    index = "01",
                    icon = Icons.Outlined.Face,
                    title = "Characters",
                    detail = "Meet the weirdos",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onExploreCharacters
                )
                LaunchCard(
                    modifier = Modifier.weight(1f),
                    index = "02",
                    icon = Icons.Outlined.Public,
                    title = "Locations",
                    detail = "Worlds unknown",
                    accent = MaterialTheme.colorScheme.tertiary,
                    onClick = onExploreLocations
                )
            }
        }

        item {
            PortalCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onExploreEpisodes)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.VideoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "03  /  EPISODE ARCHIVE",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Episode Archive", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Every experiment, disaster and adventure.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "↗",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "RICKIMORTY 2.0  •  UNOFFICIAL FAN EXPERIENCE",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "DATA VIA THE RICK AND MORTY API",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPortal(onExploreCharacters: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(430.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF141220),
                        Color(0xFF11101B),
                        Color(0xFF0F1B17)
                    )
                )
            )
    ) {
        PortalArtwork(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxSize()
        )

        // Keep the left copy readable while allowing the portal to remain visible behind it.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0B0A12).copy(alpha = 0.72f),
                            Color(0xFF0B0A12).copy(alpha = 0.48f),
                            Color(0xFF0B0A12).copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFB7F36B))
                )
                Text(
                    "  MULTIVERSE ACCESS  /  ONLINE",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFB7F36B)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(0.70f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "A UNIVERSE\nOF BAD IDEAS.",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color(0xFFF6F2FF),
                    lineHeight = MaterialTheme.typography.displaySmall.lineHeight
                )
                Text(
                    "Infinite dimensions. Unusual residents. Absolutely no responsible travel advice.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFD4D0DF),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Button(
                    onClick = onExploreCharacters,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB7F36B),
                        contentColor = Color(0xFF10120D)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                ) {
                    Text(
                        "EXPLORE THE MULTIVERSE",
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Text(
                "CAUTION: PORTAL FLUID NOT INCLUDED",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFB7F36B)
            )
        }
    }
}

@Composable
private fun PortalArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        // Shift the portal toward the lower-right so it no longer competes with the copy.
        val center = Offset(size.width * 0.94f, size.height * 0.72f)
        val radius = size.minDimension * 0.24f

        val stars = listOf(
            Offset(0.58f, 0.12f), Offset(0.91f, 0.16f), Offset(0.48f, 0.31f),
            Offset(0.96f, 0.39f), Offset(0.61f, 0.67f), Offset(0.89f, 0.77f),
            Offset(0.52f, 0.88f), Offset(0.98f, 0.91f), Offset(0.72f, 0.08f)
        )
        stars.forEachIndexed { index, point ->
            drawCircle(
                color = Color(0xFFE8E0FF).copy(alpha = if (index % 2 == 0) 0.8f else 0.42f),
                radius = if (index % 3 == 0) 2.2.dp.toPx() else 1.3.dp.toPx(),
                center = Offset(size.width * point.x, size.height * point.y)
            )
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFB7F36B).copy(alpha = 0.28f),
                    Color(0xFF79C943).copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.55f
            ),
            radius = radius * 1.55f,
            center = center
        )
        drawCircle(
            color = Color(0xFFB7F36B).copy(alpha = 0.68f),
            radius = radius,
            center = center,
            style = Stroke(width = 6.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF79C943).copy(alpha = 0.48f),
            radius = radius * 0.82f,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFB7F36B).copy(alpha = 0.88f),
                    Color(0xFF245A32).copy(alpha = 0.82f),
                    Color(0xFF10152C)
                ),
                center = center,
                radius = radius * 0.82f
            ),
            radius = radius * 0.78f,
            center = center
        )
        drawCircle(
            color = Color(0xFFE2FFB8).copy(alpha = 0.32f),
            radius = radius * 0.96f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawLine(
            color = Color(0xFFB7F36B).copy(alpha = 0.28f),
            start = Offset(center.x - radius * 1.45f, center.y + radius * 1.15f),
            end = Offset(center.x + radius * 1.35f, center.y - radius * 1.1f),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun LaunchCard(
    modifier: Modifier,
    index: String,
    icon: ImageVector,
    title: String,
    detail: String,
    accent: Color,
    onClick: () -> Unit
) {
    PortalCard(modifier = modifier.clickable(onClick = onClick)) {
        Text(
            when (index) { "01" -> "01  /  PEOPLE INDEX"; "02" -> "02  /  DIMENSION ATLAS"; else -> "$index  /  FIELD GUIDE" },
            style = MaterialTheme.typography.labelLarge,
            color = accent
        )
        Spacer(Modifier.height(12.dp))
        Surface(
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(14.dp),
            color = accent.copy(alpha = 0.14f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(
            detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                "↗",
                style = MaterialTheme.typography.titleLarge,
                color = accent.copy(alpha = 0.78f)
            )
        }
    }
}

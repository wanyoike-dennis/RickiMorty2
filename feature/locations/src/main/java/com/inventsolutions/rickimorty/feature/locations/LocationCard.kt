package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.core.designsystem.component.PortalCard
import com.inventsolutions.rickimorty.domain.model.Location

@Composable
fun LocationCard(
    location: Location,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    onFavoriteClick: () -> Unit = {}
) {
    val type = location.type
    val locationIcon = when {
        type.contains("station", ignoreCase = true) || type.contains("spacecraft", ignoreCase = true) ->
            Icons.Outlined.RocketLaunch
        type.contains("microverse", ignoreCase = true) -> Icons.Outlined.Science
        type.contains("tv", ignoreCase = true) -> Icons.Outlined.Tv
        type.contains("resort", ignoreCase = true) || type.contains("hotel", ignoreCase = true) ->
            Icons.Outlined.Hotel
        type.contains("dream", ignoreCase = true) || type.contains("fantasy", ignoreCase = true) ->
            Icons.Outlined.Explore
        else -> Icons.Outlined.Public
    }
    val locationTint = when {
        type.contains("station", ignoreCase = true) || type.contains("spacecraft", ignoreCase = true) -> Color(0xFF8DB7FF)
        type.contains("planet", ignoreCase = true) -> Color(0xFF79C9A5)
        type.contains("microverse", ignoreCase = true) -> Color(0xFFBE9BFF)
        type.contains("tv", ignoreCase = true) -> Color(0xFFFFC078)
        type.contains("resort", ignoreCase = true) || type.contains("hotel", ignoreCase = true) -> Color(0xFFFFA3C7)
        type.contains("dream", ignoreCase = true) || type.contains("fantasy", ignoreCase = true) -> Color(0xFFFFD27D)
        else -> MaterialTheme.colorScheme.primary
    }
    val visibleDimension = location.dimension.takeIf {
        it.isNotBlank() && !it.equals("unknown", ignoreCase = true)
    }
    val residentLabel = if (location.residentCount == 1) "1 resident" else "${location.residentCount} residents"
    val metadata = buildList {
        add(location.type.ifBlank { "Unknown type" })
        visibleDimension?.let(::add)
        add(residentLabel)
    }.joinToString(" · ")

    PortalCard(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(15.dp),
                color = locationTint.copy(alpha = 0.13f)
            ) {
                Icon(
                    imageVector = locationIcon,
                    contentDescription = null,
                    tint = locationTint,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = location.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (location.residentCount >= 10 && location.residentPreviews.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-9).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    location.residentPreviews.take(3).forEach { resident ->
                        AsyncImage(
                            model = resident.imageUrl,
                            contentDescription = resident.name,
                            modifier = Modifier
                                .size(29.dp)
                                .clip(CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isSaved) "Remove ${location.name} from saved" else "Save ${location.name}",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Open ${location.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

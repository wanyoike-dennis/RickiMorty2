package com.inventsolutions.rickimorty.feature.episodes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.PortalCard
import com.inventsolutions.rickimorty.domain.model.Episode
@Composable
fun EpisodeCard(episode: Episode, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PortalCard(modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
            Text(episode.code, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            Text(episode.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(episode.airDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("EPISODE #\${episode.id}", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

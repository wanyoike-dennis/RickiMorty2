package com.inventsolutions.rickimorty.feature.episodes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inventsolutions.rickimorty.core.designsystem.component.PortalCard
import com.inventsolutions.rickimorty.core.designsystem.component.SectionHeader

@Composable
fun EpisodesScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent
            ) {
                Column(
                    modifier = Modifier.background(
                        Brush.linearGradient(listOf(Color(0xFF3A2549), Color(0xFF20223E), Color(0xFF173A3D)))
                    ).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("CLASSIFIED TRANSMISSIONS  /  003", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFD166), fontWeight = FontWeight.Bold)
                    Text("THE STORY\nSO FAR.", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFF6F2FF), fontWeight = FontWeight.Black)
                    Text("Every experiment, disaster and adventure in the archive.", style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD0C9E5))
                    Text("ARCHIVE CONNECTION  •  PENDING", style = MaterialTheme.typography.labelSmall, color = Color(0xFF69E6C1))
                }
            }
        }
        item {
            SectionHeader("Episode archive", "Browse by season, then revisit the chaos.")
        }
        item {
            PortalCard(Modifier.fillMaxWidth()) {
                Text("📼  TRANSMISSION LOG", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text("No transmissions decoded", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
                Text("The episode explorer will be connected in the next expedition phase, with season details and character appearances.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
        }
        item {
            PortalCard(Modifier.fillMaxWidth()) {
                Text("ARCHIVE FEATURES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                Text("Season index  •  Air dates  •  Character appearances", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

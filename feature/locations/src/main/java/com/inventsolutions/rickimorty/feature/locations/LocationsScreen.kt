package com.inventsolutions.rickimorty.feature.locations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
fun LocationsScreen(modifier: Modifier = Modifier) {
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
                        Brush.linearGradient(listOf(Color(0xFF193C45), Color(0xFF202344), Color(0xFF35234A)))
                    ).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("DIMENSIONAL ATLAS  /  002", style = MaterialTheme.typography.labelLarge, color = Color(0xFF69E6C1), fontWeight = FontWeight.Bold)
                    Text("WORLDS\nWITHOUT LIMITS.", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFF6F2FF), fontWeight = FontWeight.Black)
                    Text("From familiar suburbs to places that should not exist.", style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD0C9E5))
                    Text("COORDINATE SCANNER  •  STANDBY", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD166))
                }
            }
        }
        item {
            SectionHeader("Explore the atlas", "Every stop has a story. Some have hostile wildlife.")
        }
        item {
            PortalCard(Modifier.fillMaxWidth()) {
                Text("🪐  LOCATION DATABASE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                Text("Coordinates not yet acquired", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
                Text("The location explorer is queued for the next expedition phase. Worlds, dimensions and resident lists will appear here once connected to the API.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
        }
        item {
            RowlessAtlasCard()
        }
    }
}

@Composable
private fun RowlessAtlasCard() {
    PortalCard(Modifier.fillMaxWidth()) {
        Text("ATLAS INDEX", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text("Dimensions  •  Planets  •  Residents", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        Text("Search and filtering will unlock when location data is implemented.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
    }
}

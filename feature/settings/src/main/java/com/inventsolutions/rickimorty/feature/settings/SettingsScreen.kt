package com.inventsolutions.rickimorty.feature.settings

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
fun SettingsScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent
            ) {
                Column(
                    modifier = Modifier.background(
                        Brush.linearGradient(listOf(Color(0xFF20233F), Color(0xFF183B3A), Color(0xFF352342)))
                    ).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("TRAVELER CONFIGURATION  /  005", style = MaterialTheme.typography.labelLarge, color = Color(0xFFB7F36B), fontWeight = FontWeight.Bold)
                    Text("MAKE YOURSELF\nAT HOME.", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFF6F2FF), fontWeight = FontWeight.Black)
                    Text("A few controls for your journey through the multiverse.", style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD0C9E5))
                }
            }
        }
        item {
            SectionHeader("System preferences", "Your current expedition configuration.")
        }
        item {
            PortalCard(Modifier.fillMaxWidth()) {
                Text("🎨  APPEARANCE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                Text("Portal-dark theme", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 9.dp))
                Text("The cosmic dark palette is active. Light and persistent theme preferences can be added in a dedicated settings pass.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
            }
        }
        item {
            PortalCard(Modifier.fillMaxWidth()) {
                Text("🛸  ABOUT THIS EXPEDITION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text("RickiMorty 2.0", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 9.dp))
                Text("An unofficial fan experience for exploring characters, locations and episodes from across the multiverse. Data provided by the Rick and Morty API.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
            }
        }
    }
}

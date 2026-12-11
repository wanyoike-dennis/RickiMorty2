package com.inventsolutions.rickimorty.feature.favourites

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
fun FavouritesScreen(modifier: Modifier = Modifier) {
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
                        Brush.linearGradient(listOf(Color(0xFF45243D), Color(0xFF29213F), Color(0xFF17383A)))
                    ).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("PERSONAL MULTIVERSE INDEX  /  004", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFF9BCB), fontWeight = FontWeight.Bold)
                    Text("KEEP YOUR\nFAVORITE WEIRDOS.", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFF6F2FF), fontWeight = FontWeight.Black)
                    Text("A private collection of characters and places worth finding again.", style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD0C9E5))
                }
            }
        }
        item {
            SectionHeader("Saved across dimensions", "Your personal shortlist, all in one place.")
        }
        item {
            PortalCard(Modifier.fillMaxWidth()) {
                Text("♡  COLLECTION STATUS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text("Your collection is waiting", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
                Text("Save characters and locations to build your own multiverse index. Favourite management will be enabled with the offline and persistence phase.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

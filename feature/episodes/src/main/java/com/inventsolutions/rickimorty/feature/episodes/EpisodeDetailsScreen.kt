package com.inventsolutions.rickimorty.feature.episodes

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.inventsolutions.rickimorty.core.designsystem.component.EmptyState
import com.inventsolutions.rickimorty.core.designsystem.component.ErrorState
import com.inventsolutions.rickimorty.core.designsystem.component.LoadingState
import com.inventsolutions.rickimorty.domain.model.EpisodeCharacter

private const val WATCHED_PREFS = "episode_progress"
private const val WATCHED_IDS_KEY = "watched_episode_ids"

@Composable
fun EpisodeDetailsScreen(
    episodeId: Int,
    onCharacterClick: (Int) -> Unit,
    onEpisodeNavigate: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    watchedOverride: Boolean? = null,
    onWatchedChange: ((Boolean) -> Unit)? = null,
    viewModel: EpisodesViewModel = hiltViewModel()
) {
    val state by viewModel.detailsState.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()
    val context = LocalContext.current
    var internalWatched by remember(episodeId) { mutableStateOf(false) }
    val watched = watchedOverride ?: internalWatched

    LaunchedEffect(episodeId) {
        viewModel.loadDetails(episodeId)
        internalWatched = isEpisodeWatched(context, episodeId)
    }

    when (val result = state) {
        EpisodeDetailsUiState.Loading ->
            LoadingState("Opening episode file…", modifier.fillMaxSize().padding(32.dp))

        is EpisodeDetailsUiState.Error ->
            ErrorState(result.message, viewModel::retryDetails, modifier.fillMaxSize().padding(28.dp))

        is EpisodeDetailsUiState.Success -> {
            val episode = result.episode
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    EpisodeHero(
                        title = episode.name,
                        code = episode.code,
                        airDate = episode.airDate,
                        characterCount = episode.characters.size,
                        watched = watched,
                        isSaved = isSaved,
                        onToggleSaved = viewModel::toggleSaved,
                        onWatchedToggle = {
                            val next = !watched
                            if (onWatchedChange != null) onWatchedChange(next) else {
                                internalWatched = next
                                setEpisodeWatched(context, episodeId, next)
                            }
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "CAST",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            "${episode.characters.size} total",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (episode.characters.isEmpty()) {
                    item {
                        EmptyState(
                            "No appearances recorded",
                            "The archive has no character records for this episode.",
                            Icons.Outlined.People,
                            Modifier.padding(vertical = 20.dp)
                        )
                    }
                } else {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column {
                                episode.characters.forEachIndexed { index, character ->
                                    EpisodeCharacterRow(character) { onCharacterClick(character.id) }
                                    if (index < episode.characters.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 82.dp),
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                                            thickness = 0.7.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    EpisodeNavigation(
                        episodeId = episode.id,
                        onNavigate = onEpisodeNavigate
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeNavigation(episodeId: Int, onNavigate: (Int) -> Unit) {
    val previousId = episodeId - 1
    val nextId = episodeId + 1
    val previousCode = episodeCodeForId(previousId)
    val nextCode = episodeCodeForId(nextId)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        if (previousCode != null) Surface(onClick = { onNavigate(previousId) }, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
            Text("‹ $previousCode", Modifier.padding(horizontal = 14.dp, vertical = 11.dp), style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace), color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        } else Box(Modifier.size(1.dp))
        if (nextCode != null) Surface(onClick = { onNavigate(nextId) }, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
            Text("$nextCode ›", Modifier.padding(horizontal = 14.dp, vertical = 11.dp), style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace), color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun episodeCodeForId(id: Int): String? {
    val seasonLengths = listOf(11, 10, 10, 10, 10)
    if (id < 1 || id > seasonLengths.sum()) return null
    var remaining = id
    seasonLengths.forEachIndexed { index, length ->
        if (remaining <= length) return "S${(index + 1).toString().padStart(2, '0')}E${remaining.toString().padStart(2, '0')}"
        remaining -= length
    }
    return null
}
@Composable
private fun EpisodeHero(
    title: String,
    code: String,
    airDate: String,
    characterCount: Int,
    watched: Boolean,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    onWatchedToggle: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(colors.primary.copy(alpha = 0.20f), colors.tertiary.copy(alpha = 0.09f), colors.surface)
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                "EPISODE FILE",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                androidx.compose.material3.IconButton(onClick = onToggleSaved) {
                    Icon(if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isSaved) "Remove episode from saved" else "Save episode",
                        tint = if (isSaved) Color(0xFFFF9BCB) else colors.onSurfaceVariant)
                }
                Surface(
                    onClick = onWatchedToggle,
                    shape = RoundedCornerShape(50),
                    color = if (watched) colors.primary.copy(alpha = 0.16f) else colors.surfaceVariant
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(if (watched) Icons.Outlined.Check else Icons.Outlined.RadioButtonUnchecked, contentDescription = null, modifier = Modifier.size(15.dp), tint = if (watched) colors.primary else colors.onSurfaceVariant)
                        Text(if (watched) "WATCHED" else "WATCH", style = MaterialTheme.typography.labelSmall, color = if (watched) colors.primary else colors.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    }
                }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    code,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                    color = colors.primary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    airDate.ifBlank { "Air date unknown" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
            HorizontalDivider(color = colors.onSurface.copy(alpha = 0.08f))
            EpisodeStat("FEATURED CHARACTERS", characterCount.toString(), Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun EpisodeStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
            .padding(horizontal = 9.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = if (label == "CODE") FontFamily.Monospace else FontFamily.Default,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EpisodeCharacterRow(character: EpisodeCharacter, onClick: () -> Unit) {
    val statusColor = when (character.status.lowercase()) {
        "alive" -> Color(0xFF65C98A)
        "dead" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = character.imageUrl,
                contentDescription = character.name,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(13.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    character.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier.size(7.dp).clip(RoundedCornerShape(50)).background(statusColor)
                    )
                    Text(
                        "${character.status} · ${character.species}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                androidx.compose.material.icons.Icons.Outlined.ChevronRight,
                contentDescription = "Open character",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun isEpisodeWatched(context: Context, episodeId: Int): Boolean =
    episodeId.toString() in context.getSharedPreferences(WATCHED_PREFS, Context.MODE_PRIVATE)
        .getStringSet(WATCHED_IDS_KEY, emptySet()).orEmpty()

private fun setEpisodeWatched(context: Context, episodeId: Int, watched: Boolean) {
    val preferences = context.getSharedPreferences(WATCHED_PREFS, Context.MODE_PRIVATE)
    val updatedIds = preferences.getStringSet(WATCHED_IDS_KEY, emptySet()).orEmpty().toMutableSet()
    if (watched) updatedIds.add(episodeId.toString()) else updatedIds.remove(episodeId.toString())
    preferences.edit().putStringSet(WATCHED_IDS_KEY, updatedIds).apply()
}

package com.inventsolutions.rickimorty

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.inventsolutions.rickimorty.domain.model.DiscoveryType
import com.inventsolutions.rickimorty.feature.characterdetails.CharacterDetailsScreen
import com.inventsolutions.rickimorty.feature.characters.CharactersScreen
import com.inventsolutions.rickimorty.feature.episodes.EpisodeDetailsScreen
import com.inventsolutions.rickimorty.feature.episodes.EpisodesScreen
import com.inventsolutions.rickimorty.feature.favourites.FavouritesScreen
import com.inventsolutions.rickimorty.feature.favourites.FavouritesViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.inventsolutions.rickimorty.feature.home.HomeScreen
import com.inventsolutions.rickimorty.feature.locations.LocationDetailsScreen
import com.inventsolutions.rickimorty.feature.locations.LocationsScreen
import com.inventsolutions.rickimorty.feature.settings.SettingsScreen
import com.inventsolutions.rickimorty.navigation.AppRoutes
import com.inventsolutions.rickimorty.navigation.topLevelDestinations

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RickiMortyApp() {
    val favouritesViewModel: FavouritesViewModel = hiltViewModel()
    val savedCount by favouritesViewModel.allSavedItems.collectAsState()
    val navController = rememberNavController()
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val episodeId = backStackEntry?.arguments?.getInt("episodeId") ?: 0
    var episodeWatched by remember(episodeId) { mutableStateOf(false) }
    LaunchedEffect(episodeId, currentRoute) {
        episodeWatched = episodeId.toString() in context.getSharedPreferences("episode_progress", Context.MODE_PRIVATE)
            .getStringSet("watched_episode_ids", emptySet()).orEmpty()
    }
    val isCharacterDetails = currentRoute == AppRoutes.CHARACTER_DETAILS
    val isLocationDetails = currentRoute == AppRoutes.LOCATION_DETAILS
    val isEpisodeDetails = currentRoute == AppRoutes.EPISODE_DETAILS
    val isDetailRoute = isCharacterDetails || isLocationDetails || isEpisodeDetails
    val currentTitle = when (currentRoute) {
        AppRoutes.CHARACTERS -> "Characters"
        AppRoutes.CHARACTER_DETAILS -> "Character details"
        AppRoutes.LOCATION_DETAILS -> "Location details"
        AppRoutes.LOCATIONS -> "Locations"
        AppRoutes.EPISODES -> "Episodes"
        AppRoutes.EPISODE_DETAILS -> "Episode details"
        AppRoutes.FAVOURITES -> "Saved"
        AppRoutes.SETTINGS -> "Settings"
        AppRoutes.HOME -> "Discover"
        else -> "RickiMorty 2.0"
    }
    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = {
        if (!isCharacterDetails) {
            TopAppBar(
                title = {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(currentTitle, style = MaterialTheme.typography.titleLarge)
                        if (currentRoute == AppRoutes.FAVOURITES) Text(savedCount.size.toString(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    if (isDetailRoute) IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isEpisodeDetails) {
                        IconButton(onClick = {
                            episodeWatched = !episodeWatched
                            val preferences = context.getSharedPreferences("episode_progress", Context.MODE_PRIVATE)
                            val ids = preferences.getStringSet("watched_episode_ids", emptySet()).orEmpty().toMutableSet()
                            if (episodeWatched) ids.add(episodeId.toString()) else ids.remove(episodeId.toString())
                            preferences.edit().putStringSet("watched_episode_ids", ids).apply()
                        }) {
                            Icon(
                                if (episodeWatched) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = if (episodeWatched) "Mark episode unwatched" else "Mark episode watched"
                            )
                        }
                        IconButton(onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Check out Rick and Morty episode #$episodeId in RickiMorty 2!")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share episode"))
                        }) { Icon(Icons.Outlined.Share, contentDescription = "Share episode") }
                    }
                    if (!isDetailRoute) {
                        if (currentRoute != AppRoutes.CHARACTERS && currentRoute != AppRoutes.LOCATIONS && currentRoute != AppRoutes.FAVOURITES) {
                            IconButton(onClick = {
                                navController.navigate(AppRoutes.CHARACTERS) { launchSingleTop = true }
                            }) { Icon(Icons.Outlined.Search, contentDescription = "Search") }
                        }
                        IconButton(onClick = {
                            navController.navigate(AppRoutes.SETTINGS) { launchSingleTop = true }
                        }) { Icon(Icons.Outlined.Settings, contentDescription = "Settings") }
                    }
                }
            )
        }
    }, bottomBar = {
        if (currentRoute != AppRoutes.SETTINGS && !isDetailRoute) NavigationBar {
            topLevelDestinations.forEach { destination ->
                NavigationBarItem(
                    selected = currentRoute == destination.route,
                    onClick = {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(destination.icon, contentDescription = destination.label) },
                    label = { Text(destination.label) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }) { innerPadding ->
        NavHost(navController, startDestination = AppRoutes.HOME, modifier = Modifier.padding(innerPadding)) {
            composable(AppRoutes.HOME) {
                HomeScreen(
                    onExploreCharacters = { navController.navigate(AppRoutes.CHARACTERS) },
                    onExploreLocations = { navController.navigate(AppRoutes.LOCATIONS) },
                    onExploreEpisodes = { navController.navigate(AppRoutes.EPISODES) },
                    onDiscoveryClick = { type, id ->
                        when (type) {
                            DiscoveryType.CHARACTER -> navController.navigate(AppRoutes.characterDetails(id))
                            DiscoveryType.LOCATION -> navController.navigate(AppRoutes.locationDetails(id))
                            DiscoveryType.EPISODE -> navController.navigate(AppRoutes.episodeDetails(id))
                        }
                    }
                )
            }
            composable(AppRoutes.CHARACTERS) {
                CharactersScreen(onCharacterClick = { id -> navController.navigate(AppRoutes.characterDetails(id)) })
            }
            composable(AppRoutes.CHARACTER_DETAILS,
                arguments = listOf(navArgument("characterId") { type = NavType.IntType })) { entry ->
                CharacterDetailsScreen(
                    characterId = entry.arguments?.getInt("characterId") ?: 0,
                    onBack = { navController.popBackStack() },
                    onShare = { characterName ->
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Discover $characterName in RickiMorty 2.0.")
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share character"))
                    },
                    onLocationClick = { id -> navController.navigate(AppRoutes.locationDetails(id)) },
                    onEpisodeClick = { id -> navController.navigate(AppRoutes.episodeDetails(id)) }
                )
            }
            composable(AppRoutes.LOCATIONS) {
                LocationsScreen(onLocationClick = { id -> navController.navigate(AppRoutes.locationDetails(id)) })
            }
            composable(AppRoutes.LOCATION_DETAILS,
                arguments = listOf(navArgument("locationId") { type = NavType.IntType })) { entry ->
                LocationDetailsScreen(
                    entry.arguments?.getInt("locationId") ?: 0,
                    onResidentClick = { id -> navController.navigate(AppRoutes.characterDetails(id)) }
                )
            }
            composable(AppRoutes.EPISODES) {
                EpisodesScreen(onEpisodeClick = { id -> navController.navigate(AppRoutes.episodeDetails(id)) })
            }
            composable(AppRoutes.EPISODE_DETAILS,
                arguments = listOf(navArgument("episodeId") { type = NavType.IntType })) { entry ->
                EpisodeDetailsScreen(
                    entry.arguments?.getInt("episodeId") ?: 0,
                    onCharacterClick = { id -> navController.navigate(AppRoutes.characterDetails(id)) },
                    onEpisodeNavigate = { id ->
                        navController.navigate(AppRoutes.episodeDetails(id)) { launchSingleTop = true }
                    },
                    watchedOverride = episodeWatched,
                    onWatchedChange = { watched ->
                        episodeWatched = watched
                        val preferences = context.getSharedPreferences("episode_progress", Context.MODE_PRIVATE)
                        val ids = preferences.getStringSet("watched_episode_ids", emptySet()).orEmpty().toMutableSet()
                        if (watched) ids.add(episodeId.toString()) else ids.remove(episodeId.toString())
                        preferences.edit().putStringSet("watched_episode_ids", ids).apply()
                    }
                )
            }
            composable(AppRoutes.FAVOURITES) {
                FavouritesScreen(
                    viewModel = favouritesViewModel,
                    onCharacterClick = { id -> navController.navigate(AppRoutes.characterDetails(id)) },
                    onLocationClick = { id -> navController.navigate(AppRoutes.locationDetails(id)) }
                )
            }
            composable(AppRoutes.SETTINGS) { SettingsScreen() }
        }
    }
}

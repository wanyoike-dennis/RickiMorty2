package com.inventsolutions.rickimorty.navigation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector
object AppRoutes {
    const val HOME = "home"
    const val CHARACTERS = "characters"
    const val CHARACTER_DETAILS = "character/{characterId}"
    const val LOCATIONS = "locations"
    const val LOCATION_DETAILS = "location/{locationId}"
    const val EPISODES = "episodes"
    const val EPISODE_DETAILS = "episode/{episodeId}"
    const val FAVOURITES = "favourites"
    const val SETTINGS = "settings"
    fun characterDetails(characterId: Int) = "character/$characterId"
    fun locationDetails(locationId: Int) = "location/$locationId"
    fun episodeDetails(episodeId: Int) = "episode/$episodeId"
}
data class TopLevelDestination(val route: String, val label: String, val icon: ImageVector)
val topLevelDestinations = listOf(
    TopLevelDestination(AppRoutes.HOME, "Home", Icons.Outlined.Home),
    TopLevelDestination(AppRoutes.CHARACTERS, "Characters", Icons.Outlined.Search),
    TopLevelDestination(AppRoutes.LOCATIONS, "Locations", Icons.Outlined.Public),
    TopLevelDestination(AppRoutes.EPISODES, "Episodes", Icons.Outlined.MovieCreation),
    TopLevelDestination(AppRoutes.FAVOURITES, "Saved", Icons.Outlined.FavoriteBorder)
)

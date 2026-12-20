package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.domain.model.CatalogStats
import com.inventsolutions.rickimorty.domain.model.DiscoveryItem
import com.inventsolutions.rickimorty.domain.model.DiscoveryType
import com.inventsolutions.rickimorty.domain.repository.DiscoveryRepository
import javax.inject.Inject
import kotlin.random.Random

class DiscoveryRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi
) : DiscoveryRepository {

    override suspend fun getCatalogStats(): CatalogStats {
        val characters = api.getCharacters(page = 1).info.count
        val locations = api.getLocations(page = 1).info.count
        val episodes = api.getEpisodePage(page = 1).info.count
        return CatalogStats(characters, locations, episodes)
    }

    override suspend fun getDailyFeaturedCharacter(dayOfYear: Int): DiscoveryItem {
        val firstPage = api.getCharacters(page = 1)
        val page = ((dayOfYear - 1) % firstPage.info.pages.coerceAtLeast(1)) + 1
        val result = if (page == 1) firstPage else api.getCharacters(page = page)
        val character = result.results[(dayOfYear - 1) % result.results.size.coerceAtLeast(1)]
        return DiscoveryItem(
            id = character.id,
            type = DiscoveryType.CHARACTER,
            title = character.name,
            subtitle = "${character.status} · ${character.species}",
            imageUrl = character.image
        )
    }

    override suspend fun getRandomDiscovery(): DiscoveryItem =
        when (DiscoveryType.entries.random()) {
            DiscoveryType.CHARACTER -> randomCharacter()
            DiscoveryType.LOCATION -> randomLocation()
            DiscoveryType.EPISODE -> randomEpisode()
        }

    private suspend fun randomCharacter(): DiscoveryItem {
        val firstPage = api.getCharacters(page = 1)
        val page = randomPage(firstPage.info.pages)
        val result = if (page == 1) firstPage else api.getCharacters(page = page)
        val character = result.results.randomOrNull()
            ?: error("No characters are currently available.")
        return DiscoveryItem(
            id = character.id,
            type = DiscoveryType.CHARACTER,
            title = character.name,
            subtitle = "${character.status} · ${character.species}",
            imageUrl = character.image
        )
    }

    private suspend fun randomLocation(): DiscoveryItem {
        val firstPage = api.getLocations(page = 1)
        val page = randomPage(firstPage.info.pages)
        val result = if (page == 1) firstPage else api.getLocations(page = page)
        val location = result.results.randomOrNull()
            ?: error("No locations are currently available.")
        return DiscoveryItem(
            id = location.id,
            type = DiscoveryType.LOCATION,
            title = location.name,
            subtitle = "${location.type} · ${location.dimension}"
        )
    }

    private suspend fun randomEpisode(): DiscoveryItem {
        val firstPage = api.getEpisodePage(page = 1)
        val page = randomPage(firstPage.info.pages)
        val result = if (page == 1) firstPage else api.getEpisodePage(page = page)
        val episode = result.results.randomOrNull()
            ?: error("No episodes are currently available.")
        return DiscoveryItem(
            id = episode.id,
            type = DiscoveryType.EPISODE,
            title = episode.name,
            subtitle = "${episode.episode} · ${episode.air_date}"
        )
    }

    private fun randomPage(pageCount: Int): Int =
        if (pageCount <= 1) 1 else Random.nextInt(from = 1, until = pageCount + 1)
}

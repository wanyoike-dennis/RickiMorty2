package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.CharacterPageDto
import com.inventsolutions.rickimorty.data.remote.dto.EpisodeDto
import com.inventsolutions.rickimorty.data.remote.dto.EpisodePageDto
import com.inventsolutions.rickimorty.data.remote.dto.LocationDto
import com.inventsolutions.rickimorty.data.remote.dto.LocationPageDto
import com.inventsolutions.rickimorty.data.remote.dto.NamedResourceDto
import com.inventsolutions.rickimorty.data.remote.dto.PageInfoDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DiscoveryRepositoryImplTest {
    private val api = mockk<RickAndMortyApi>()
    private lateinit var repository: DiscoveryRepositoryImpl

    @Before
    fun setUp() {
        repository = DiscoveryRepositoryImpl(api)
        coEvery { api.getCharacters(any(), any(), any(), any(), any()) } answers {
            val page = firstArg<Int>()
            CharacterPageDto(PageInfoDto(60, 3, null, null), listOf(character.copy(id = page)))
        }
        coEvery { api.getLocations(any(), any(), any(), any()) } answers {
            val page = firstArg<Int>()
            LocationPageDto(PageInfoDto(60, 3, null, null), listOf(location.copy(id = page)))
        }
        coEvery { api.getEpisodePage(any(), any(), any()) } answers {
            val page = firstArg<Int>()
            EpisodePageDto(PageInfoDto(60, 3, null, null), listOf(episode.copy(id = page)))
        }
    }

    @Test
    fun `random discovery selects an item from a page in the API reported range`() = runTest {
        val item = repository.getRandomDiscovery()

        assertTrue(item.id in 1..3)
        assertTrue(item.title.isNotBlank())
        assertTrue(item.subtitle.isNotBlank())
    }

    private companion object {
        val character = CharacterDto(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            origin = NamedResourceDto("Earth", ""),
            location = NamedResourceDto("Citadel", ""),
            image = "https://example.com/rick.png",
            episode = emptyList(),
            url = "",
            created = ""
        )
        val location = LocationDto(1, "Citadel", "Space station", "Unknown", emptyList(), "", "")
        val episode = EpisodeDto(1, "Pilot", "December 2, 2013", "S01E01")
    }
}

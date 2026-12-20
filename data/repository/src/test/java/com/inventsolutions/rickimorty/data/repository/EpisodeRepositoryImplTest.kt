package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.entity.EpisodeEntity
import com.inventsolutions.rickimorty.core.database.dao.EpisodeDao
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.EpisodeDto
import com.inventsolutions.rickimorty.domain.model.EpisodeFilters
import com.inventsolutions.rickimorty.data.remote.dto.NamedResourceDto
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class EpisodeRepositoryImplTest {
    private val api = mockk<RickAndMortyApi>()
    private val json = Json { ignoreUnknownKeys = true }
    private val episodeDao = mockk<EpisodeDao>(relaxed = true)
    private val database = mockk<RickiMortyDatabase> {
        every { episodeDao() } returns episodeDao
    }
    private val repository = EpisodeRepositoryImpl(api, json, database)

    @Test
    fun episodeDetailsFallsBackToCachedSnapshotWhenOffline() = runTest {
        val character = CharacterDto(
            id = 42,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            origin = NamedResourceDto("Earth (C-137)", ""),
            location = NamedResourceDto("Earth (Replacement Dimension)", ""),
            image = "https://example.com/rick.png",
            episode = emptyList(),
            url = "",
            created = ""
        )
        coEvery { api.getEpisode(1) } throws IOException("offline")
        coEvery { episodeDao.getById(1) } returns EpisodeEntity(
            id = 1,
            name = "Pilot",
            airDate = "December 2, 2013",
            code = "S01E01",
            characterCount = 1,
            characterSnapshotsJson = json.encodeToString(listOf(character)),
            detailsCached = true,
            updatedAt = 100L
        )

        val result = repository.getEpisodeDetails(1)

        assertEquals(true, result.isOfflineSnapshot)
        assertEquals("Rick Sanchez", result.characters.single().name)
    }

    @Test
    fun episodeDetailsLoadsCharactersFromBatchResponse() = runTest {
        val episode = EpisodeDto(
            id = 1,
            name = "Pilot",
            air_date = "December 2, 2013",
            episode = "S01E01",
            characters = listOf("https://rickandmortyapi.com/api/character/42")
        )
        val character = CharacterDto(
            id = 42,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            origin = NamedResourceDto("Earth (C-137)", ""),
            location = NamedResourceDto("Earth (Replacement Dimension)", ""),
            image = "https://example.com/rick.png",
            episode = emptyList(),
            url = "",
            created = ""
        )
        coEvery { api.getEpisode(1) } returns episode
        coEvery { api.getCharactersByIds("42") } returns json.encodeToJsonElement(character)

        val result = repository.getEpisodeDetails(1)

        assertEquals("Pilot", result.name)
        assertEquals("S01E01", result.code)
        assertEquals(1, result.characters.size)
        assertEquals("Rick Sanchez", result.characters.single().name)
        assertEquals(42, result.characters.single().id)
    }

    @Test
    fun episodeDetailsKeepsCachedCharactersAndMarksResultPartialWhenRefreshFails() = runTest {
        val episode = EpisodeDto(
            id = 1,
            name = "Pilot",
            air_date = "December 2, 2013",
            episode = "S01E01",
            characters = listOf("https://rickandmortyapi.com/api/character/42")
        )
        val cachedCharacter = CharacterDto(
            id = 42,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            origin = NamedResourceDto("Earth (C-137)", ""),
            location = NamedResourceDto("Earth (Replacement Dimension)", ""),
            image = "https://example.com/rick.png",
            episode = emptyList(),
            url = "",
            created = ""
        )
        coEvery { api.getEpisode(1) } returns episode
        coEvery { api.getCharactersByIds("42") } throws IOException("offline")
        coEvery { episodeDao.getById(1) } returns EpisodeEntity(
            id = 1, name = "Pilot", airDate = "December 2, 2013", code = "S01E01",
            characterCount = 1, characterSnapshotsJson = json.encodeToString(listOf(cachedCharacter)),
            detailsCached = true, updatedAt = 100L
        )

        val result = repository.getEpisodeDetails(1)

        assertEquals(true, result.isPartial)
        assertEquals("Rick Sanchez", result.characters.single().name)
    }
    @Test
    fun episodeFilterCacheKeyIsStableAcrossWhitespaceAndCase() {
        assertEquals(
            EpisodeFilters(name = "  Rick  ", seasonCode = "S01").cacheKey(),
            EpisodeFilters(name = "rick", seasonCode = "s01").cacheKey()
        )
    }

    @Test
    fun episodeNameSearchEscapesSqlWildcards() {
        assertEquals("""%rick\\%\\_\\\\morty%""", """rick%_\\morty""".toSqlContainsPattern())
    }

}

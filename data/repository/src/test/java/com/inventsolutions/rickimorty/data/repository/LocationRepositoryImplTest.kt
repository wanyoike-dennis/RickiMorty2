package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.dao.LocationDao
import com.inventsolutions.rickimorty.core.database.entity.LocationEntity
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.NamedResourceDto
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LocationRepositoryImplTest {
    private val api = mockk<RickAndMortyApi>()
    private val json = Json { ignoreUnknownKeys = true }
    private val database = mockk<RickiMortyDatabase>()
    private val locationDao = mockk<LocationDao>(relaxed = true)
    private val repository = LocationRepositoryImpl(api, json, database)

    init {
        every { database.locationDao() } returns locationDao
    }

    @Test
    fun locationDetailsFallsBackToCachedSnapshotWhenOffline() = runTest {
        val resident = CharacterDto(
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
        coEvery { api.getLocation(1) } throws IOException("offline")
        coEvery { locationDao.getById(1) } returns LocationEntity(
            id = 1,
            name = "Earth",
            type = "Planet",
            dimension = "Dimension C-137",
            residentCount = 1,
            residentSnapshotsJson = json.encodeToString(listOf(resident)),
            detailsCached = true,
            updatedAt = 100L
        )

        val result = repository.getLocationDetails(1)

        assertTrue(result.isOfflineSnapshot)
        assertEquals("Earth", result.name)
        assertEquals("Rick Sanchez", result.residents.single().name)
    }

    @Test
    fun locationDetailsKeepsCachedResidentsAndMarksResultPartialWhenRefreshFails() = runTest {
        val location = com.inventsolutions.rickimorty.data.remote.dto.LocationDto(
            id = 1, name = "Earth", type = "Planet", dimension = "Dimension C-137",
            residents = listOf("https://rickandmortyapi.com/api/character/42"), url = "", created = ""
        )
        val cachedResident = CharacterDto(
            id = 42, name = "Rick Sanchez", status = "Alive", species = "Human", type = "",
            gender = "Male", origin = NamedResourceDto("Earth (C-137)", ""),
            location = NamedResourceDto("Earth (Replacement Dimension)", ""),
            image = "https://example.com/rick.png", episode = emptyList(), url = "", created = ""
        )
        coEvery { api.getLocation(1) } returns location
        coEvery { api.getCharactersByIds("42") } throws IOException("offline")
        coEvery { locationDao.getById(1) } returns LocationEntity(
            id = 1, name = "Earth", type = "Planet", dimension = "Dimension C-137",
            residentCount = 1, residentSnapshotsJson = json.encodeToString(listOf(cachedResident)),
            detailsCached = true, updatedAt = 100L
        )

        val result = repository.getLocationDetails(1)

        assertTrue(result.isPartial)
        assertEquals("Rick Sanchez", result.residents.single().name)
    }
}

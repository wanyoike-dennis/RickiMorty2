package com.inventsolutions.rickimorty.data.mapper

import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.LocationDto
import com.inventsolutions.rickimorty.data.remote.dto.NamedResourceDto
import org.junit.Assert.assertEquals
import org.junit.Test

class LocationMappersTest {
    @Test
    fun locationDtoMapsExplorerFields() {
        val dto = LocationDto(
            id = 3,
            name = "Citadel of Ricks",
            type = "Space station",
            dimension = "unknown",
            residents = listOf("https://rickandmortyapi.com/api/character/1"),
            url = "https://rickandmortyapi.com/api/location/3",
            created = "2017-11-10T12:42:04.162Z"
        )

        val location = dto.toDomain()

        assertEquals(3, location.id)
        assertEquals("Citadel of Ricks", location.name)
        assertEquals("Space station", location.type)
        assertEquals("unknown", location.dimension)
        assertEquals(1, location.residentCount)
    }

    @Test
    fun characterDtoMapsToResidentSummary() {
        val dto = CharacterDto(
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
            url = "https://rickandmortyapi.com/api/character/1",
            created = "2017-11-04T18:48:46.250Z"
        )

        val resident = dto.toResidentCharacter()

        assertEquals(1, resident.id)
        assertEquals("Rick Sanchez", resident.name)
        assertEquals("Alive", resident.status)
        assertEquals("Human", resident.species)
        assertEquals("https://example.com/rick.png", resident.imageUrl)
    }
}

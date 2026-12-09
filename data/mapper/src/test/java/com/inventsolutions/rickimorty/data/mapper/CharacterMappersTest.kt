package com.inventsolutions.rickimorty.data.mapper

import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.NamedResourceDto
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterMappersTest {
    @Test
    fun remoteCharacterMapsAllExplorerFieldsIntoDatabaseEntity() {
        val dto = CharacterDto(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            origin = NamedResourceDto("Earth (C-137)", ""),
            location = NamedResourceDto("Citadel of Ricks", ""),
            image = "https://example.com/rick.png",
            episode = listOf("episode/1", "episode/2"),
            url = "character/1",
            created = "2017-11-04T18:48:46.250Z"
        )

        val entity = dto.toEntity()

        assertEquals(1, entity.id)
        assertEquals("Rick Sanchez", entity.name)
        assertEquals("Earth (C-137)", entity.originName)
        assertEquals("Citadel of Ricks", entity.locationName)
        assertEquals(2, entity.episodeCount)
        assertEquals("Male", entity.gender)
    }

    @Test
    fun databaseCharacterMapsToDomainModel() {
        val entity = CharacterEntity(
            id = 2,
            name = "Morty Smith",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            imageUrl = "https://example.com/morty.png",
            originName = "Earth",
            locationName = "Earth",
            episodeCount = 12
        )

        val character = entity.toDomain()

        assertEquals(entity.id, character.id)
        assertEquals(entity.name, character.name)
        assertEquals(entity.imageUrl, character.imageUrl)
        assertEquals(entity.episodeCount, character.episodeCount)
    }
}
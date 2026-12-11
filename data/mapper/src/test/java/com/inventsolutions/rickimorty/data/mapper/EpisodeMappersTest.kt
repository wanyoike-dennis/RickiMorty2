package com.inventsolutions.rickimorty.data.mapper
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.EpisodeDto
import com.inventsolutions.rickimorty.data.remote.dto.NamedResourceDto
import org.junit.Assert.assertEquals
import org.junit.Test
class EpisodeMappersTest {
    @Test fun episodeDtoMapsToDomain() {
        val result = EpisodeDto(1, "Pilot", "December 2, 2013", "S01E01").toDomain()
        assertEquals(1, result.id); assertEquals("Pilot", result.name)
        assertEquals("December 2, 2013", result.airDate); assertEquals("S01E01", result.code)
    }
    @Test fun characterDtoMapsToEpisodeCharacter() {
        val dto = CharacterDto(7, "Abadango Cluster Princess", "Alive", "Alien", "", "Female",
            NamedResourceDto("Abadango", ""), NamedResourceDto("Abadango", ""),
            "https://example.com/character.png", emptyList(), "", "")
        val result = dto.toEpisodeCharacter()
        assertEquals(7, result.id); assertEquals("Abadango Cluster Princess", result.name)
        assertEquals("Alive", result.status); assertEquals("https://example.com/character.png", result.imageUrl)
    }
}

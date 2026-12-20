package com.inventsolutions.rickimorty.data.mapper
import com.inventsolutions.rickimorty.core.database.entity.EpisodeEntity
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.EpisodeDto
import com.inventsolutions.rickimorty.domain.model.Episode
import com.inventsolutions.rickimorty.domain.model.EpisodeCharacter
import com.inventsolutions.rickimorty.domain.model.EpisodeDetails
fun EpisodeDto.toDomain(): Episode = Episode(id, name, air_date, episode)
fun EpisodeDto.toDetails(characters: List<EpisodeCharacter>): EpisodeDetails =
    EpisodeDetails(id, name, air_date, episode, characters)
fun CharacterDto.toEpisodeCharacter(): EpisodeCharacter = EpisodeCharacter(id, name, status, species, image)


fun EpisodeEntity.toDomain(): Episode = Episode(
    id = id,
    name = name,
    airDate = airDate,
    code = code,
    characterCount = characterCount
)

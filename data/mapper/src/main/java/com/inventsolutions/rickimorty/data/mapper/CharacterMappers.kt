package com.inventsolutions.rickimorty.data.mapper

import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.domain.model.Character

fun CharacterDto.toEntity(): CharacterEntity = CharacterEntity(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    imageUrl = image,
    originName = origin.name,
    locationName = location.name,
    episodeCount = episode.size
)

fun CharacterEntity.toDomain(): Character = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    imageUrl = imageUrl,
    originName = originName,
    locationName = locationName,
    episodeCount = episodeCount
)
package com.inventsolutions.rickimorty.data.mapper

import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.LocationDto
import com.inventsolutions.rickimorty.domain.model.Location
import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.model.ResidentCharacter

fun LocationDto.toDomain(): Location = Location(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residentCount = residents.size
)

fun LocationDto.toDetails(residents: List<ResidentCharacter>): LocationDetails =
    LocationDetails(
        id = id,
        name = name,
        type = type,
        dimension = dimension,
        residents = residents
    )

fun CharacterDto.toResidentCharacter(): ResidentCharacter = ResidentCharacter(
    id = id,
    name = name,
    status = status,
    species = species,
    imageUrl = image
)

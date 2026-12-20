package com.inventsolutions.rickimorty.domain.model

data class CharacterDetails(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val imageUrl: String,
    val originName: String,
    val locationName: String,
    val episodeAppearances: List<EpisodeAppearance>,
    val isOfflineSnapshot: Boolean = false,
    val isPartial: Boolean = false,
    val originId: Int? = null,
    val locationId: Int? = null,
    val sameLocationCharacters: List<ResidentCharacter> = emptyList()
)

data class EpisodeAppearance(val id: Int, val name: String, val episodeCode: String, val airDate: String)

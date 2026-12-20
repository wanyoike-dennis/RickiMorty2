package com.inventsolutions.rickimorty.domain.model

data class Episode(
    val id: Int,
    val name: String,
    val airDate: String,
    val code: String,
    val characterCount: Int = 0
)

data class EpisodeFilters(
    val name: String = "",
    val seasonCode: String? = null
)

data class EpisodeDetails(
    val id: Int,
    val name: String,
    val airDate: String,
    val code: String,
    val characters: List<EpisodeCharacter>,
    val isOfflineSnapshot: Boolean = false,
    val isPartial: Boolean = false
)

data class EpisodeCharacter(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val imageUrl: String
)

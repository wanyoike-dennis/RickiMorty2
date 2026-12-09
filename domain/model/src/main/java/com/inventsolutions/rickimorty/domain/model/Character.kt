package com.inventsolutions.rickimorty.domain.model

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val imageUrl: String,
    val originName: String,
    val locationName: String,
    val episodeCount: Int
)

data class CharacterFilters(
    val name: String = "",
    val status: String? = null,
    val species: String? = null,
    val gender: String? = null
) {
    fun cacheKey(): String = listOf(
        name.trim().lowercase(),
        status.orEmpty().lowercase(),
        species.orEmpty().lowercase(),
        gender.orEmpty().lowercase()
    ).joinToString("|")
}
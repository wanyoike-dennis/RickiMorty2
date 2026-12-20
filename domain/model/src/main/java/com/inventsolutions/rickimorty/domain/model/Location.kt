package com.inventsolutions.rickimorty.domain.model

data class Location(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residentCount: Int,
    val residentPreviews: List<ResidentCharacter> = emptyList()
)

data class LocationFilters(
    val name: String = "",
    val type: String? = null,
    val dimension: String? = null
)

data class LocationDetails(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: List<ResidentCharacter>,
    val isOfflineSnapshot: Boolean = false,
    val isPartial: Boolean = false
)

data class ResidentCharacter(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val imageUrl: String
)
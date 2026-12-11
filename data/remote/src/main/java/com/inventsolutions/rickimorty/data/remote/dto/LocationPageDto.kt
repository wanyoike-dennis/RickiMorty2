package com.inventsolutions.rickimorty.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LocationPageDto(
    val info: PageInfoDto,
    val results: List<LocationDto>
)

@Serializable
data class LocationDto(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: List<String>,
    val url: String,
    val created: String
)

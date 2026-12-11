package com.inventsolutions.rickimorty.data.remote.dto
import kotlinx.serialization.Serializable
@Serializable
data class EpisodeDto(
    val id: Int, val name: String, val air_date: String, val episode: String,
    val characters: List<String> = emptyList(), val url: String = "", val created: String = ""
)

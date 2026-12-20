package com.inventsolutions.rickimorty.data.remote.dto
import kotlinx.serialization.Serializable
@Serializable
data class EpisodePageDto(val info: PageInfoDto, val results: List<EpisodeDto>)

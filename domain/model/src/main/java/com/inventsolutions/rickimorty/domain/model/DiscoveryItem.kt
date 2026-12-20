package com.inventsolutions.rickimorty.domain.model

enum class DiscoveryType {
    CHARACTER,
    LOCATION,
    EPISODE
}

data class DiscoveryItem(
    val id: Int,
    val type: DiscoveryType,
    val title: String,
    val subtitle: String,
    val imageUrl: String = ""
)

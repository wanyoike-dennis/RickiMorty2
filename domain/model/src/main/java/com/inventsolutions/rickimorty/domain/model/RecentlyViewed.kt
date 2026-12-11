package com.inventsolutions.rickimorty.domain.model

enum class RecentlyViewedType {
    CHARACTER,
    LOCATION,
    EPISODE
}

data class RecentlyViewed(
    val id: Int,
    val type: RecentlyViewedType,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val viewedAt: Long
)

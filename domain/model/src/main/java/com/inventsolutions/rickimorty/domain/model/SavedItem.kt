package com.inventsolutions.rickimorty.domain.model

enum class SavedItemType {
    CHARACTER,
    LOCATION
}

data class SavedItem(
    val id: Int,
    val type: SavedItemType,
    val title: String,
    val imageUrl: String,
    val subtitle: String,
    val description: String,
    val savedAt: Long
)
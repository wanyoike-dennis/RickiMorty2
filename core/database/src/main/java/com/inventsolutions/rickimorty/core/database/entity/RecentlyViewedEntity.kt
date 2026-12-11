package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity

@Entity(
    tableName = "recently_viewed",
    primaryKeys = ["itemType", "itemId"]
)
data class RecentlyViewedEntity(
    val itemType: String,
    val itemId: Int,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val viewedAt: Long
)

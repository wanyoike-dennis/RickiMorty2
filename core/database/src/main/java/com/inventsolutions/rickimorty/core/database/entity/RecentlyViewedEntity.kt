package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "recently_viewed",
    primaryKeys = ["itemType", "itemId"],
    indices = [Index(value = ["viewedAt"])]
)
data class RecentlyViewedEntity(
    val itemType: String,
    val itemId: Int,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val viewedAt: Long
)

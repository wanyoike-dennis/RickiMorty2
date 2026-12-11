package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity

@Entity(
    tableName = "saved_items",
    primaryKeys = ["itemType", "itemId"]
)
data class SavedItemEntity(
    val itemType: String,
    val itemId: Int,
    val title: String,
    val imageUrl: String,
    val subtitle: String,
    val description: String,
    val savedAt: Long
)
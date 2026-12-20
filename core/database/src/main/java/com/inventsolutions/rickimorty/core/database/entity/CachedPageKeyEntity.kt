package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity

@Entity(tableName = "cached_page_keys", primaryKeys = ["queryKey", "itemId"])
data class CachedPageKeyEntity(
    val queryKey: String,
    val itemId: Int,
    val previousKey: Int?,
    val nextKey: Int?
)
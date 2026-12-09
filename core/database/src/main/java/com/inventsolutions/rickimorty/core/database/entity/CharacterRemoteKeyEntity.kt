package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity

@Entity(tableName = "character_remote_keys", primaryKeys = ["queryKey", "characterId"])
data class CharacterRemoteKeyEntity(
    val queryKey: String,
    val characterId: Int,
    val previousKey: Int?,
    val nextKey: Int?
)
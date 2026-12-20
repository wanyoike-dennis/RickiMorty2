package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "character_query_cache",
    primaryKeys = ["queryKey", "characterId"],
    indices = [Index(value = ["queryKey", "pageNumber", "pagePosition"])]
)
data class CharacterQueryEntity(
    val queryKey: String,
    val characterId: Int,
    val pageNumber: Int,
    val pagePosition: Int
)
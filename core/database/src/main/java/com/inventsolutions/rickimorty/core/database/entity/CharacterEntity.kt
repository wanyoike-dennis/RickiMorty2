package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String = "",
    val gender: String = "",
    val imageUrl: String,
    val originName: String,
    val locationName: String,
    val episodeCount: Int = 0
)
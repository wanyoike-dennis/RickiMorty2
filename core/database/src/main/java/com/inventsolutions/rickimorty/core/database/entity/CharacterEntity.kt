package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: String,
    val species: String,
    @ColumnInfo(defaultValue = "''") val type: String = "",
    @ColumnInfo(defaultValue = "''") val gender: String = "",
    val imageUrl: String,
    val originName: String,
    val locationName: String,
    @ColumnInfo(defaultValue = "0") val episodeCount: Int = 0,
    @ColumnInfo(defaultValue = "0") val pageNumber: Int = 0,
    @ColumnInfo(defaultValue = "0") val pagePosition: Int = 0
)
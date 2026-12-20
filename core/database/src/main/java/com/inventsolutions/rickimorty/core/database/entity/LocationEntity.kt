package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residentCount: Int,
    val residentSnapshotsJson: String = "[]",
    val detailsCached: Boolean = false,
    val updatedAt: Long = 0L
)
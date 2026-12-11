package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val airDate: String,
    val code: String,
    val characterCount: Int,
    val characterSnapshotsJson: String = "[]",
    val detailsCached: Boolean = false,
    val updatedAt: Long = 0L
)
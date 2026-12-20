package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "episode_query_cache",
    primaryKeys = ["queryKey", "episodeId"],
    indices = [Index(value = ["queryKey", "pageNumber", "pagePosition"])]
)
data class EpisodeQueryEntity(
    val queryKey: String,
    val episodeId: Int,
    val pageNumber: Int,
    val pagePosition: Int
)
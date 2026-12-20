package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.EpisodeQueryEntity

@Dao
interface EpisodeQueryCacheDao {
    @Upsert
    suspend fun upsert(items: List<EpisodeQueryEntity>)

    @Query("DELETE FROM episode_query_cache WHERE queryKey = :queryKey")
    suspend fun clear(queryKey: String)
}
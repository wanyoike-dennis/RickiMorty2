package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.CharacterQueryEntity

@Dao
interface CharacterQueryCacheDao {
    @Upsert
    suspend fun upsert(entries: List<CharacterQueryEntity>)

    @Query("DELETE FROM character_query_cache WHERE queryKey = :queryKey")
    suspend fun clearQuery(queryKey: String)
}
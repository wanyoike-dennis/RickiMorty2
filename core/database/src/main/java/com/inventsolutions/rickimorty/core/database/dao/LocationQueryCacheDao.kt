package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.LocationQueryEntity

@Dao
interface LocationQueryCacheDao {
    @Upsert
    suspend fun upsert(items: List<LocationQueryEntity>)

    @Query("DELETE FROM location_query_cache WHERE queryKey = :queryKey")
    suspend fun clear(queryKey: String)
}
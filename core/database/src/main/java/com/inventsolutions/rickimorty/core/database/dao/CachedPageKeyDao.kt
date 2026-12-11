package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.rickimorty.core.database.entity.CachedPageKeyEntity

@Dao
interface CachedPageKeyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(keys: List<CachedPageKeyEntity>)

    @Query("SELECT * FROM cached_page_keys WHERE queryKey = :queryKey AND itemId = :itemId LIMIT 1")
    suspend fun get(queryKey: String, itemId: Int): CachedPageKeyEntity?

    @Query("DELETE FROM cached_page_keys WHERE queryKey = :queryKey")
    suspend fun clear(queryKey: String)
}
package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.rickimorty.core.database.entity.CharacterRemoteKeyEntity

@Dao
interface CharacterRemoteKeyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKeys(keys: List<CharacterRemoteKeyEntity>)

    @Query("SELECT * FROM character_remote_keys WHERE queryKey = :queryKey AND characterId = :characterId LIMIT 1")
    suspend fun remoteKey(queryKey: String, characterId: Int): CharacterRemoteKeyEntity?

    @Query("DELETE FROM character_remote_keys WHERE queryKey = :queryKey")
    suspend fun clearKeys(queryKey: String)
}
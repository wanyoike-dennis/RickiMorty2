package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {

    @Query("SELECT * FROM characters ORDER BY name COLLATE NOCASE ASC")
    fun observeCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :characterId LIMIT 1")
    suspend fun getCharacter(characterId: Int): CharacterEntity?

    @Upsert
    suspend fun upsertCharacters(characters: List<CharacterEntity>)

    @Query("DELETE FROM characters WHERE id = :characterId")
    suspend fun deleteCharacter(characterId: Int)

    @Query("DELETE FROM characters")
    suspend fun clearCharacters()
}

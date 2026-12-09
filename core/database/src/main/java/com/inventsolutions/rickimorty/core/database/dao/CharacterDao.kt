package com.inventsolutions.rickimorty.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY pageNumber ASC, pagePosition ASC")
    fun observeCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :characterId LIMIT 1")
    suspend fun getCharacter(characterId: Int): CharacterEntity?

    @Query("""
        SELECT * FROM characters
        WHERE name LIKE '%' || :name || '%' COLLATE NOCASE
          AND (:status IS NULL OR status = :status COLLATE NOCASE)
          AND (:species IS NULL OR species = :species COLLATE NOCASE)
          AND (:gender IS NULL OR gender = :gender COLLATE NOCASE)
        ORDER BY pageNumber ASC, pagePosition ASC
    """)
    fun pagingSource(name: String, status: String?, species: String?, gender: String?): PagingSource<Int, CharacterEntity>

    @Upsert
    suspend fun upsertCharacters(characters: List<CharacterEntity>)

    @Query("DELETE FROM characters")
    suspend fun clearCharacters()

    @Query("DELETE FROM characters WHERE id = :characterId")
    suspend fun deleteCharacter(characterId: Int)
}
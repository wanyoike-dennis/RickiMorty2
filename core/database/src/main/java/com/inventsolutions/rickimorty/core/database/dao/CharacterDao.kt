package com.inventsolutions.rickimorty.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY character_query_cache.pageNumber ASC, character_query_cache.pagePosition ASC")
    fun observeCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :characterId LIMIT 1")
    suspend fun getCharacter(characterId: Int): CharacterEntity?

    @Query("""
        SELECT characters.* FROM characters
        INNER JOIN character_query_cache ON character_query_cache.characterId = characters.id
        WHERE character_query_cache.queryKey = :queryKey
          AND characters.name LIKE '%' || :name || '%' COLLATE NOCASE
          AND (:status IS NULL OR characters.status = :status COLLATE NOCASE)
          AND (:species IS NULL OR characters.species = :species COLLATE NOCASE)
          AND (:gender IS NULL OR characters.gender = :gender COLLATE NOCASE)
        ORDER BY pageNumber ASC, pagePosition ASC
    """)
    fun pagingSource(queryKey: String, name: String, status: String?, species: String?, gender: String?): PagingSource<Int, CharacterEntity>

    @Upsert
    suspend fun upsertCharacters(characters: List<CharacterEntity>)

    @Query("DELETE FROM characters")
    suspend fun clearCharacters()

    @Query("DELETE FROM characters WHERE id = :characterId")
    suspend fun deleteCharacter(characterId: Int)
}
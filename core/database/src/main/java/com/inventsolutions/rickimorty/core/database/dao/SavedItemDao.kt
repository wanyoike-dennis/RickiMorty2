package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.SavedItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedItemDao {
    @Query("SELECT * FROM saved_items ORDER BY savedAt DESC")
    fun observeSavedItems(): Flow<List<SavedItemEntity>>

    @Query("SELECT * FROM saved_items WHERE itemType = :itemType AND itemId = :itemId LIMIT 1")
    fun observeSavedItem(itemType: String, itemId: Int): Flow<SavedItemEntity?>

    @Query("SELECT itemId FROM saved_items WHERE itemType = :itemType")
    fun observeSavedIds(itemType: String): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_items WHERE itemType = :itemType AND itemId = :itemId)")
    fun observeIsSaved(itemType: String, itemId: Int): Flow<Boolean>

    @Upsert
    suspend fun save(item: SavedItemEntity)

    @Query("DELETE FROM saved_items WHERE itemType = :itemType AND itemId = :itemId")
    suspend fun remove(itemType: String, itemId: Int)
}
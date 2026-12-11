package com.inventsolutions.rickimorty.domain.repository

import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import kotlinx.coroutines.flow.Flow

interface SavedItemsRepository {
    fun observeSavedItems(): Flow<List<SavedItem>>
    fun observeSavedItem(type: SavedItemType, id: Int): Flow<SavedItem?>
    fun observeSavedIds(type: SavedItemType): Flow<Set<Int>>
    fun observeIsSaved(type: SavedItemType, id: Int): Flow<Boolean>
    suspend fun save(item: SavedItem)
    suspend fun remove(type: SavedItemType, id: Int)
}
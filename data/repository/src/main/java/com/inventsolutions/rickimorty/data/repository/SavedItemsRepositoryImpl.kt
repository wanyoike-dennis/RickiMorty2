package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.core.database.dao.SavedItemDao
import com.inventsolutions.rickimorty.core.database.entity.SavedItemEntity
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.repository.SavedItemsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SavedItemsRepositoryImpl @Inject constructor(
    private val savedItemDao: SavedItemDao
) : SavedItemsRepository {
    override fun observeSavedItems(): Flow<List<SavedItem>> =
        savedItemDao.observeSavedItems().map { items -> items.map(SavedItemEntity::toDomain) }

    override fun observeSavedItem(type: SavedItemType, id: Int): Flow<SavedItem?> =
        savedItemDao.observeSavedItem(type.name, id).map { it?.toDomain() }

    override fun observeSavedIds(type: SavedItemType): Flow<Set<Int>> =
        savedItemDao.observeSavedIds(type.name).map { ids -> ids.toSet() }

    override fun observeIsSaved(type: SavedItemType, id: Int): Flow<Boolean> =
        savedItemDao.observeIsSaved(type.name, id)

    override suspend fun save(item: SavedItem) {
        savedItemDao.save(item.toEntity())
    }

    override suspend fun remove(type: SavedItemType, id: Int) {
        savedItemDao.remove(type.name, id)
    }
}

private fun SavedItemEntity.toDomain() = SavedItem(
    id = itemId,
    type = SavedItemType.valueOf(itemType),
    title = title,
    imageUrl = imageUrl,
    subtitle = subtitle,
    description = description,
    savedAt = savedAt
)

private fun SavedItem.toEntity() = SavedItemEntity(
    itemType = type.name,
    itemId = id,
    title = title,
    imageUrl = imageUrl,
    subtitle = subtitle,
    description = description,
    savedAt = savedAt
)
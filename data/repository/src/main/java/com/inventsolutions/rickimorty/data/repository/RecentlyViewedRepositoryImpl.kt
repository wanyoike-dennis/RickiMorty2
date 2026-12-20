package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.core.database.dao.RecentlyViewedDao
import com.inventsolutions.rickimorty.core.database.entity.RecentlyViewedEntity
import com.inventsolutions.rickimorty.domain.model.RecentlyViewed
import com.inventsolutions.rickimorty.domain.model.RecentlyViewedType
import com.inventsolutions.rickimorty.domain.repository.RecentlyViewedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecentlyViewedRepositoryImpl @Inject constructor(
    private val dao: RecentlyViewedDao
) : RecentlyViewedRepository {
    override fun observeRecentlyViewed(limit: Int): Flow<List<RecentlyViewed>> =
        dao.observeRecentlyViewed(limit.coerceIn(1, MAX_RECENT_ITEMS))
            .map { items -> items.map(RecentlyViewedEntity::toDomain) }

    override suspend fun record(item: RecentlyViewed) {
        dao.record(item.toEntity(), MAX_RECENT_ITEMS)
    }

    private companion object {
        const val MAX_RECENT_ITEMS = 60
    }
}

private fun RecentlyViewedEntity.toDomain() = RecentlyViewed(
    id = itemId,
    type = RecentlyViewedType.valueOf(itemType),
    title = title,
    subtitle = subtitle,
    imageUrl = imageUrl,
    viewedAt = viewedAt
)

private fun RecentlyViewed.toEntity() = RecentlyViewedEntity(
    itemType = type.name,
    itemId = id,
    title = title,
    subtitle = subtitle,
    imageUrl = imageUrl,
    viewedAt = viewedAt
)

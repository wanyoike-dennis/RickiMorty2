package com.inventsolutions.rickimorty.domain.repository

import com.inventsolutions.rickimorty.domain.model.RecentlyViewed
import kotlinx.coroutines.flow.Flow

interface RecentlyViewedRepository {
    fun observeRecentlyViewed(limit: Int = 12): Flow<List<RecentlyViewed>>
    suspend fun record(item: RecentlyViewed)
}

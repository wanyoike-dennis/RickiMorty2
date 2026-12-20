package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.model.RecentlyViewed
import com.inventsolutions.rickimorty.domain.repository.RecentlyViewedRepository
import javax.inject.Inject

class RecordRecentlyViewedUseCase @Inject constructor(
    private val repository: RecentlyViewedRepository
) {
    suspend operator fun invoke(item: RecentlyViewed) = repository.record(item)
}

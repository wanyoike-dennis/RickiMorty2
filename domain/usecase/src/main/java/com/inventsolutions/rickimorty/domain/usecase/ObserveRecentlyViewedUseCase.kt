package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.repository.RecentlyViewedRepository
import javax.inject.Inject

class ObserveRecentlyViewedUseCase @Inject constructor(
    private val repository: RecentlyViewedRepository
) {
    operator fun invoke(limit: Int = 12) = repository.observeRecentlyViewed(limit)
}

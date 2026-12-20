package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.repository.DiscoveryRepository
import javax.inject.Inject

class GetRandomDiscoveryUseCase @Inject constructor(
    private val repository: DiscoveryRepository
) {
    suspend operator fun invoke() = repository.getRandomDiscovery()
    suspend fun getCatalogStats() = repository.getCatalogStats()
    suspend fun getDailyFeaturedCharacter(dayOfYear: Int) =
        repository.getDailyFeaturedCharacter(dayOfYear)
}

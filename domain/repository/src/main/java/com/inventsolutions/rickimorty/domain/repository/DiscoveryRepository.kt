package com.inventsolutions.rickimorty.domain.repository

import com.inventsolutions.rickimorty.domain.model.CatalogStats
import com.inventsolutions.rickimorty.domain.model.DiscoveryItem

interface DiscoveryRepository {
    suspend fun getRandomDiscovery(): DiscoveryItem
    suspend fun getCatalogStats(): CatalogStats
    suspend fun getDailyFeaturedCharacter(dayOfYear: Int): DiscoveryItem
}

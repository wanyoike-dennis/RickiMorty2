package com.inventsolutions.rickimorty.domain.repository

import com.inventsolutions.rickimorty.domain.model.DiscoveryItem

interface DiscoveryRepository {
    suspend fun getRandomDiscovery(): DiscoveryItem
}

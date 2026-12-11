package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.repository.DiscoveryRepository
import javax.inject.Inject

class GetRandomDiscoveryUseCase @Inject constructor(
    private val repository: DiscoveryRepository
) {
    suspend operator fun invoke() = repository.getRandomDiscovery()
}

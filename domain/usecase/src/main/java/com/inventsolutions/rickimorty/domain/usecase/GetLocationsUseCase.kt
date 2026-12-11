package com.inventsolutions.rickimorty.domain.usecase

import androidx.paging.PagingData
import com.inventsolutions.rickimorty.domain.model.Location
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import com.inventsolutions.rickimorty.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLocationsUseCase @Inject constructor(
    private val repository: LocationRepository
) {
    operator fun invoke(filters: LocationFilters): Flow<PagingData<Location>> =
        repository.getLocations(filters)
}

class GetLocationDetailsUseCase @Inject constructor(
    private val repository: LocationRepository
) {
    suspend operator fun invoke(locationId: Int) =
        repository.getLocationDetails(locationId)
}

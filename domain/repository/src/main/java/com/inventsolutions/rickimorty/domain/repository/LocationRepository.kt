package com.inventsolutions.rickimorty.domain.repository

import androidx.paging.PagingData
import com.inventsolutions.rickimorty.domain.model.Location
import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getLocations(filters: LocationFilters): Flow<PagingData<Location>>
    suspend fun getLocationDetails(locationId: Int): LocationDetails
}

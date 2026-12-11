package com.inventsolutions.rickimorty.feature.locations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import com.inventsolutions.rickimorty.domain.usecase.GetLocationDetailsUseCase
import com.inventsolutions.rickimorty.domain.usecase.GetLocationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LocationDetailsUiState {
    data object Loading : LocationDetailsUiState
    data class Success(val location: LocationDetails) : LocationDetailsUiState
    data class Error(val message: String) : LocationDetailsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LocationsViewModel @Inject constructor(
    getLocations: GetLocationsUseCase,
    private val getLocationDetails: GetLocationDetailsUseCase
) : ViewModel() {
    private val _filters = MutableStateFlow(LocationFilters())
    val filters = _filters.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    private val _typeText = MutableStateFlow("")
    val typeText = _typeText.asStateFlow()

    private val _dimensionText = MutableStateFlow("")
    val dimensionText = _dimensionText.asStateFlow()

    val locations = _filters.flatMapLatest(getLocations::invoke).cachedIn(viewModelScope)
    private var filterJob: Job? = null

    private val _detailsState = MutableStateFlow<LocationDetailsUiState>(LocationDetailsUiState.Loading)
    val detailsState = _detailsState.asStateFlow()
    private var currentLocationId: Int? = null
    private var detailsJob: Job? = null

    fun updateSearch(query: String) {
        _searchText.value = query
        scheduleFilterUpdate()
    }

    fun updateType(query: String) {
        _typeText.value = query
        scheduleFilterUpdate()
    }

    fun updateDimension(query: String) {
        _dimensionText.value = query
        scheduleFilterUpdate()
    }

    private fun scheduleFilterUpdate() {
        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            delay(350)
            _filters.value = LocationFilters(
                name = _searchText.value,
                type = _typeText.value.trim().takeIf(String::isNotBlank),
                dimension = _dimensionText.value.trim().takeIf(String::isNotBlank)
            )
        }
    }

    fun loadDetails(locationId: Int) {
        if (currentLocationId == locationId && _detailsState.value is LocationDetailsUiState.Success) return
        currentLocationId = locationId
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _detailsState.value = LocationDetailsUiState.Loading
            _detailsState.value = try {
                LocationDetailsUiState.Success(getLocationDetails(locationId))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                LocationDetailsUiState.Error(
                    exception.message?.takeIf(String::isNotBlank)
                        ?: "We couldn't load this location. Check your connection and try again."
                )
            }
        }
    }

    fun retryDetails() {
        currentLocationId?.let(::loadDetails)
    }
}

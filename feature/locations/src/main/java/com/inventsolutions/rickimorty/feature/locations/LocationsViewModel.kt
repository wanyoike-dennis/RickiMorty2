package com.inventsolutions.rickimorty.feature.locations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.inventsolutions.rickimorty.domain.model.Location
import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.usecase.GetLocationDetailsUseCase
import com.inventsolutions.rickimorty.domain.usecase.GetLocationsUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedIdsUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.RemoveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LocationDetailsUiState {
    data object Loading : LocationDetailsUiState
    data class Success(val location: LocationDetails, val isOfflineSnapshot: Boolean = false) : LocationDetailsUiState
    data class Error(val message: String) : LocationDetailsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LocationsViewModel @Inject constructor(
    getLocations: GetLocationsUseCase,
    private val getLocationDetails: GetLocationDetailsUseCase,
    private val observeSavedItem: ObserveSavedItemUseCase,
    observeSavedIds: ObserveSavedIdsUseCase,
    private val saveItem: SaveItemUseCase,
    private val removeSavedItem: RemoveSavedItemUseCase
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
    val savedLocationIds = observeSavedIds(SavedItemType.LOCATION)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())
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

    fun toggleSaved(location: Location) {
        viewModelScope.launch {
            if (location.id in savedLocationIds.value) {
                removeSavedItem(SavedItemType.LOCATION, location.id)
            } else {
                saveItem(
                    SavedItem(
                        id = location.id,
                        type = SavedItemType.LOCATION,
                        title = location.name,
                        imageUrl = "",
                        subtitle = location.type.ifBlank { "Unknown type" },
                        description = location.dimension.ifBlank { "Unknown dimension" },
                        savedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun toggleSaved(location: LocationDetails) {
        viewModelScope.launch {
            if (location.id in savedLocationIds.value) {
                removeSavedItem(SavedItemType.LOCATION, location.id)
            } else {
                saveItem(
                    SavedItem(
                        id = location.id,
                        type = SavedItemType.LOCATION,
                        title = location.name,
                        imageUrl = "",
                        subtitle = location.type.ifBlank { "Unknown type" },
                        description = location.dimension.ifBlank { "Unknown dimension" },
                        savedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun loadDetails(locationId: Int) {
        if (currentLocationId == locationId && _detailsState.value is LocationDetailsUiState.Success) return
        currentLocationId = locationId
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _detailsState.value = LocationDetailsUiState.Loading
            _detailsState.value = try {
                getLocationDetails(locationId).let { details ->
                    LocationDetailsUiState.Success(details, isOfflineSnapshot = details.isOfflineSnapshot)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                val snapshot = observeSavedItem(SavedItemType.LOCATION, locationId).first()
                if (snapshot != null) {
                    LocationDetailsUiState.Success(
                        LocationDetails(
                            id = snapshot.id,
                            name = snapshot.title,
                            type = snapshot.subtitle,
                            dimension = snapshot.description,
                            residents = emptyList()
                        ),
                        isOfflineSnapshot = true
                    )
                } else {
                    LocationDetailsUiState.Error(
                        exception.message?.takeIf(String::isNotBlank)
                            ?: "We couldn't load this location. Check your connection and try again."
                    )
                }
            }
        }
    }

    fun retryDetails() {
        currentLocationId?.let(::loadDetails)
    }
}
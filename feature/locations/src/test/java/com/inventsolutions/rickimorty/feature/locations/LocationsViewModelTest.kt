package com.inventsolutions.rickimorty.feature.locations

import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.usecase.GetLocationDetailsUseCase
import com.inventsolutions.rickimorty.domain.usecase.GetLocationsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getLocations = mockk<GetLocationsUseCase>(relaxed = true)
    private val getLocationDetails = mockk<GetLocationDetailsUseCase>()
    private lateinit var viewModel: LocationsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = LocationsViewModel(getLocations, getLocationDetails)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadDetails exposes location and residents on success`() = runTest(dispatcher) {
        val details = LocationDetails(
            id = 3,
            name = "Citadel of Ricks",
            type = "Space station",
            dimension = "unknown",
            residents = emptyList()
        )
        coEvery { getLocationDetails(3) } returns details

        viewModel.loadDetails(3)
        advanceUntilIdle()

        assertEquals(LocationDetailsUiState.Success(details), viewModel.detailsState.value)
    }

    @Test
    fun `loadDetails exposes a readable error when request fails`() = runTest(dispatcher) {
        coEvery { getLocationDetails(4) } throws IllegalStateException("Network unavailable")

        viewModel.loadDetails(4)
        advanceUntilIdle()

        assertEquals(
            "Network unavailable",
            (viewModel.detailsState.value as LocationDetailsUiState.Error).message
        )
    }
}

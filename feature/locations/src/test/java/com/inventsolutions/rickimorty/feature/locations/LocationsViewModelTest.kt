package com.inventsolutions.rickimorty.feature.locations

import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.usecase.GetLocationDetailsUseCase
import com.inventsolutions.rickimorty.domain.usecase.GetLocationsUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedIdsUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.RemoveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.RecordRecentlyViewedUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
    private val observeSavedIds = mockk<ObserveSavedIdsUseCase>()
    private val observeSavedItem = mockk<ObserveSavedItemUseCase>()
    private lateinit var viewModel: LocationsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { observeSavedIds(SavedItemType.LOCATION) } returns flowOf(emptySet<Int>())
        every { observeSavedItem(any(), any()) } returns flowOf(null)
        viewModel = LocationsViewModel(
            getLocations,
            getLocationDetails,
            observeSavedItem,
            observeSavedIds,
            mockk<SaveItemUseCase>(relaxed = true),
            mockk<RemoveSavedItemUseCase>(relaxed = true),
            mockk<RecordRecentlyViewedUseCase>(relaxed = true)
        )
    }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `loadDetails exposes location and residents on success`() = runTest(dispatcher) {
        val details = LocationDetails(3, "Citadel of Ricks", "Space station", "unknown", emptyList())
        coEvery { getLocationDetails(3) } returns details

        viewModel.loadDetails(3)
        advanceUntilIdle()

        assertEquals(LocationDetailsUiState.Success(details), viewModel.detailsState.value)
    }

    @Test
    fun `loadDetails exposes a friendly error when no snapshot exists`() = runTest(dispatcher) {
        coEvery { getLocationDetails(4) } throws IllegalStateException("Unable to resolve host")

        viewModel.loadDetails(4)
        advanceUntilIdle()

        assertEquals(
            "This location couldn't be loaded. Check your connection and try again.",
            (viewModel.detailsState.value as LocationDetailsUiState.Error).message
        )
    }

    @Test
    fun `loadDetails falls back to saved location snapshot when offline`() = runTest(dispatcher) {
        val snapshot = SavedItem(
            id = 5,
            type = SavedItemType.LOCATION,
            title = "Citadel of Ricks",
            imageUrl = "",
            subtitle = "Space station",
            description = "Unknown dimension",
            savedAt = 100L
        )
        coEvery { getLocationDetails(5) } throws IllegalStateException("Network unavailable")
        every { observeSavedItem(SavedItemType.LOCATION, 5) } returns flowOf(snapshot)

        viewModel.loadDetails(5)
        advanceUntilIdle()

        val state = viewModel.detailsState.value as LocationDetailsUiState.Success
        assertEquals(true, state.isOfflineSnapshot)
        assertEquals("Citadel of Ricks", state.location.name)
    }
}

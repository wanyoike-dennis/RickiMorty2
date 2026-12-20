package com.inventsolutions.rickimorty.feature.characterdetails

import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.repository.SavedItemsRepository
import com.inventsolutions.rickimorty.domain.usecase.GetCharacterDetailsUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveIsSavedUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.RecordRecentlyViewedUseCase
import com.inventsolutions.rickimorty.domain.usecase.RemoveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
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
class CharacterDetailsViewModelTest {
    private val getDetails = mockk<GetCharacterDetailsUseCase>()
    private val observeIsSaved = mockk<ObserveIsSavedUseCase>(relaxed = true)
    private val savedItemsRepository = mockk<SavedItemsRepository>()
    private val observeSavedItem = ObserveSavedItemUseCase(savedItemsRepository)
    private lateinit var viewModel: CharacterDetailsViewModel

    private fun createViewModel() {
        viewModel = CharacterDetailsViewModel(
            getDetails,
            observeIsSaved,
            observeSavedItem,
            mockk<SaveItemUseCase>(relaxed = true),
            mockk<RemoveSavedItemUseCase>(relaxed = true),
            mockk<RecordRecentlyViewedUseCase>(relaxed = true)
        )
    }

    @Before
    fun setUp() {
        // Main is configured inside each runTest with that test's scheduler.
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `load emits details on success`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        createViewModel()

        val character = CharacterDetails(
            1, "Rick Sanchez", "Alive", "Human", "", "Male",
            "https://example.com/rick.png", "Earth (C-137)", "Citadel of Ricks", emptyList()
        )
        coEvery { getDetails(1) } returns character

        viewModel.load(1)
        advanceUntilIdle()

        assertEquals(CharacterDetailsUiState.Success(character), viewModel.uiState.value)
    }

    @Test
    fun `load exposes friendly error when request fails and no snapshot exists`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        createViewModel()

        every { savedItemsRepository.observeSavedItem(SavedItemType.CHARACTER, 2) } returns flowOf(null)
        coEvery { getDetails(2) } throws IllegalStateException("Unable to resolve host")

        viewModel.load(2)
        advanceUntilIdle()

        assertEquals(
            "This character couldn't be loaded. Check your connection and try again.",
            (viewModel.uiState.value as CharacterDetailsUiState.Error).message
        )
    }

    @Test
    fun `load falls back to saved snapshot when offline`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        createViewModel()

        val snapshot = SavedItem(
            id = 2,
            type = SavedItemType.CHARACTER,
            title = "Morty Smith",
            imageUrl = "https://example.com/morty.png",
            subtitle = "Alive · Human",
            description = "Earth",
            savedAt = 100L
        )
        coEvery { getDetails(2) } throws IllegalStateException("Network unavailable")
        every { savedItemsRepository.observeSavedItem(SavedItemType.CHARACTER, 2) } returns flowOf(snapshot)

        viewModel.load(2)
        advanceUntilIdle()

        val result = viewModel.uiState.value
        org.junit.Assert.assertTrue(
            "Expected offline Success but actual ViewModel state was: $result",
            result is CharacterDetailsUiState.Success
        )
        val state = result as CharacterDetailsUiState.Success
        assertEquals(true, state.isOfflineSnapshot)
        assertEquals("Morty Smith", state.character.name)
        assertEquals("Human", state.character.species)
    }
}

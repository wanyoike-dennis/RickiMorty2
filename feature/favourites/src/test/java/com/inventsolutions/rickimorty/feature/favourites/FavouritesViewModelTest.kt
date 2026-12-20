package com.inventsolutions.rickimorty.feature.favourites

import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedItemsUseCase
import com.inventsolutions.rickimorty.domain.usecase.RemoveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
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
class FavouritesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val observeSavedItems = mockk<ObserveSavedItemsUseCase>()
    private val removeSavedItem = mockk<RemoveSavedItemUseCase>(relaxed = true)
    private val saveItem = mockk<SaveItemUseCase>(relaxed = true)
    private val saveItem = mockk<SaveItemUseCase>(relaxed = true)
    private lateinit var viewModel: FavouritesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { observeSavedItems() } returns flowOf(
            listOf(
                SavedItem(1, SavedItemType.CHARACTER, "Rick Sanchez", "rick.png", "Alive · Human", "Earth", 1L),
                SavedItem(2, SavedItemType.CHARACTER, "Morty Smith", "morty.png", "Alive · Human", "Earth", 2L)
            )
        )
        viewModel = FavouritesViewModel(observeSavedItems, removeSavedItem, saveItem)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search filters saved records by their display fields`() = runTest(dispatcher) {
        val collectionJob = backgroundScope.launch { viewModel.savedItems.collect {} }
        advanceUntilIdle()

        viewModel.updateSearch("morty")
        advanceUntilIdle()

        assertEquals(listOf("Morty Smith"), viewModel.savedItems.value.map(SavedItem::title))
        collectionJob.cancel()
    }

    @Test
    fun `undo restores the removed saved item`() = runTest(dispatcher) {
        val item = SavedItem(3, SavedItemType.LOCATION, "Citadel", "", "Space station", "Unknown", 3L)
        viewModel.restore(item)
        advanceUntilIdle()
        coVerify { saveItem(item) }
    }

    @Test
    fun `remove delegates to saved item use case`() = runTest(dispatcher) {
        val item = SavedItem(3, SavedItemType.LOCATION, "Citadel", "", "Space station", "Unknown", 3L)

        viewModel.remove(item)
        advanceUntilIdle()

        coVerify { removeSavedItem(SavedItemType.LOCATION, 3) }
    }
}
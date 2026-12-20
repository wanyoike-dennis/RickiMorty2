package com.inventsolutions.rickimorty.feature.home

import com.inventsolutions.rickimorty.domain.model.DiscoveryItem
import com.inventsolutions.rickimorty.domain.model.DiscoveryType
import com.inventsolutions.rickimorty.domain.usecase.GetRandomDiscoveryUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveRecentlyViewedUseCase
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
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val observeRecentlyViewed = mockk<ObserveRecentlyViewedUseCase>()
    private val getRandomDiscovery = mockk<GetRandomDiscoveryUseCase>()
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { observeRecentlyViewed(12) } returns flowOf(emptyList())
        viewModel = HomeViewModel(observeRecentlyViewed, getRandomDiscovery)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `discoverRandom exposes selected result`() = runTest(dispatcher) {
        val item = DiscoveryItem(42, DiscoveryType.CHARACTER, "Mr. Poopybutthole", "Alive · Poopybutthole", "")
        coEvery { getRandomDiscovery() } returns item

        viewModel.discoverRandom()
        advanceUntilIdle()

        assertEquals(RandomDiscoveryState.Success(item), viewModel.randomDiscoveryState.value)
    }

    @Test
    fun `discoverRandom exposes a friendly error when discovery fails`() = runTest(dispatcher) {
        coEvery { getRandomDiscovery() } throws IllegalStateException("Network unavailable")

        viewModel.discoverRandom()
        advanceUntilIdle()

        assertEquals(
            RandomDiscoveryState.Error("We couldn't open a random portal. Check your connection and try again."),
            viewModel.randomDiscoveryState.value
        )
    }
}

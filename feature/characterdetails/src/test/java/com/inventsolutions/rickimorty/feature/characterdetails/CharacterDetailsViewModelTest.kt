package com.inventsolutions.rickimorty.feature.characterdetails

import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.usecase.GetCharacterDetailsUseCase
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
class CharacterDetailsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getDetails = mockk<GetCharacterDetailsUseCase>()
    private lateinit var viewModel: CharacterDetailsViewModel

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = CharacterDetailsViewModel(getDetails)
    }

    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `load emits details on success`() = runTest(dispatcher) {
        val character = CharacterDetails(
            1, "Rick Sanchez", "Alive", "Human", "", "Male",
            "https://example.com/rick.png", "Earth (C-137)", "Citadel of Ricks", emptyList()
        )
        coEvery { getDetails(1) } returns character
        viewModel.load(1)
        advanceUntilIdle()
        assertEquals(CharacterDetailsUiState.Success(character), viewModel.uiState.value)
    }

    @Test fun `load exposes error when request fails`() = runTest(dispatcher) {
        coEvery { getDetails(2) } throws IllegalStateException("Network unavailable")
        viewModel.load(2)
        advanceUntilIdle()
        assertEquals("Network unavailable", (viewModel.uiState.value as CharacterDetailsUiState.Error).message)
    }
}
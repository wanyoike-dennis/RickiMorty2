package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.core.database.dao.SavedItemDao
import com.inventsolutions.rickimorty.core.database.entity.SavedItemEntity
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SavedItemsRepositoryImplTest {
    private val dao = mockk<SavedItemDao>(relaxed = true)
    private lateinit var repository: SavedItemsRepositoryImpl

    @Before
    fun setUp() {
        repository = SavedItemsRepositoryImpl(dao)
    }

    @Test
    fun `observeSavedItems maps persisted snapshots to domain models`() = runTest {
        every { dao.observeSavedItems() } returns flowOf(
            listOf(SavedItemEntity("CHARACTER", 1, "Rick Sanchez", "rick.png", "Alive · Human", "Earth", 10L))
        )

        val result = repository.observeSavedItems().first()

        assertEquals(
            listOf(SavedItem(1, SavedItemType.CHARACTER, "Rick Sanchez", "rick.png", "Alive · Human", "Earth", 10L)),
            result
        )
    }

    @Test
    fun `save persists a domain snapshot`() = runTest {
        val item = SavedItem(4, SavedItemType.LOCATION, "Citadel", "", "Space station", "Unknown", 20L)

        repository.save(item)

        coVerify {
            dao.save(SavedItemEntity("LOCATION", 4, "Citadel", "", "Space station", "Unknown", 20L))
        }
    }

    @Test
    fun `remove deletes only the selected type and id`() = runTest {
        repository.remove(SavedItemType.CHARACTER, 8)

        coVerify { dao.remove("CHARACTER", 8) }
    }
}
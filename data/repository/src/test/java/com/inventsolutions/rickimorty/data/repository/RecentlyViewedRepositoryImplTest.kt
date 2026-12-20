package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.core.database.dao.RecentlyViewedDao
import com.inventsolutions.rickimorty.core.database.entity.RecentlyViewedEntity
import com.inventsolutions.rickimorty.domain.model.RecentlyViewed
import com.inventsolutions.rickimorty.domain.model.RecentlyViewedType
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RecentlyViewedRepositoryImplTest {
    private val dao = mockk<RecentlyViewedDao>(relaxed = true)
    private lateinit var repository: RecentlyViewedRepositoryImpl

    @Before
    fun setUp() {
        repository = RecentlyViewedRepositoryImpl(dao)
    }

    @Test
    fun `observeRecentlyViewed maps all supported item types`() = runTest {
        every { dao.observeRecentlyViewed(12) } returns flowOf(
            listOf(
                RecentlyViewedEntity("CHARACTER", 1, "Rick Sanchez", "Alive · Human", "rick.png", 30L),
                RecentlyViewedEntity("LOCATION", 2, "Citadel", "Space station · Unknown", "", 20L),
                RecentlyViewedEntity("EPISODE", 3, "Pilot", "S01E01 · December 2, 2013", "", 10L)
            )
        )

        val result = repository.observeRecentlyViewed().first()

        assertEquals(
            listOf(
                RecentlyViewed(1, RecentlyViewedType.CHARACTER, "Rick Sanchez", "Alive · Human", "rick.png", 30L),
                RecentlyViewed(2, RecentlyViewedType.LOCATION, "Citadel", "Space station · Unknown", "", 20L),
                RecentlyViewed(3, RecentlyViewedType.EPISODE, "Pilot", "S01E01 · December 2, 2013", "", 10L)
            ),
            result
        )
    }

    @Test
    fun `record persists the latest item and applies history retention limit`() = runTest {
        val item = RecentlyViewed(9, RecentlyViewedType.EPISODE, "Pilot", "S01E01", "", 99L)

        repository.record(item)

        coVerify {
            dao.record(RecentlyViewedEntity("EPISODE", 9, "Pilot", "S01E01", "", 99L), 60)
        }
    }
}

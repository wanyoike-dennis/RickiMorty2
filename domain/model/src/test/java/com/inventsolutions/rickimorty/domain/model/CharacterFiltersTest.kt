package com.inventsolutions.rickimorty.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterFiltersTest {
    @Test
    fun cacheKeyNormalizesSearchAndFilterValues() {
        val filters = CharacterFilters(
            name = "  Rick ",
            status = "Alive",
            species = "Human",
            gender = "Male"
        )
        assertEquals("rick|alive|human|male", filters.cacheKey())
    }

    @Test
    fun emptyFiltersProduceStableCacheKey() {
        assertEquals("|||", CharacterFilters().cacheKey())
    }
}
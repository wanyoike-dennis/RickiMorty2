package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.data.remote.dto.LocationDto
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationPartialFilterTest {
    private val location = LocationDto(
        id = 3,
        name = "Citadel of Ricks",
        type = "Space station",
        dimension = "Replacement Dimension",
        residents = emptyList(),
        url = "",
        created = ""
    )

    @Test
    fun typeFilterMatchesPartialTextWithoutCaseSensitivity() {
        assertTrue(location.matchesPartialFilters(LocationFilters(type = "space")))
        assertTrue(location.matchesPartialFilters(LocationFilters(type = "STATION")))
        assertFalse(location.matchesPartialFilters(LocationFilters(type = "planet")))
    }

    @Test
    fun dimensionFilterMatchesPartialTextWithoutCaseSensitivity() {
        assertTrue(location.matchesPartialFilters(LocationFilters(dimension = "replacement")))
        assertTrue(location.matchesPartialFilters(LocationFilters(dimension = "DIMENSION")))
        assertFalse(location.matchesPartialFilters(LocationFilters(dimension = "C-137")))
    }

    @Test
    fun typeAndDimensionFiltersMustBothMatch() {
        assertTrue(
            location.matchesPartialFilters(
                LocationFilters(type = "space", dimension = "replacement")
            )
        )
        assertFalse(
            location.matchesPartialFilters(
                LocationFilters(type = "space", dimension = "C-137")
            )
        )
    }

    @Test
    fun blankFiltersDoNotRestrictResults() {
        assertTrue(
            location.matchesPartialFilters(
                LocationFilters(type = "  ", dimension = "")
            )
        )
    }
    @Test
    fun sqlContainsPatternEscapesSqlWildcardCharacters() {
        assertEquals("%Space%", "Space".toSqlContainsPattern())
        assertEquals("%50\\%\\_\\\\%", "50%_\\\\ ".trim().toSqlContainsPattern())
    }
}

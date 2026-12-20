package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.core.database.entity.LocationEntity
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
        assertTrue(location.matchesPartialFilters(LocationFilters(type = "  ", dimension = "")))
    }

    @Test
    fun residentPreviewsAreRequestedForMatchingLocationsWithoutCache() {
        val withResidents = location.copy(
            residents = listOf("https://rickandmortyapi.com/api/character/42")
        )

        assertTrue(withResidents.needsResidentPreview(LocationFilters(type = "space"), null))
        assertTrue(
            withResidents.needsResidentPreview(
                LocationFilters(type = "space"),
                LocationEntity(
                    id = 3,
                    name = location.name,
                    type = location.type,
                    dimension = location.dimension,
                    residentCount = 1
                )
            )
        )
    }

    @Test
    fun residentPreviewsAreSkippedForFilteredOutOrAlreadyCachedLocations() {
        val withResidents = location.copy(
            residents = listOf("https://rickandmortyapi.com/api/character/42")
        )
        val cached = LocationEntity(
            id = 3,
            name = location.name,
            type = location.type,
            dimension = location.dimension,
            residentCount = 1,
            residentSnapshotsJson = """[{"id":42}]"""
        )

        assertFalse(withResidents.needsResidentPreview(LocationFilters(type = "planet"), null))
        assertFalse(withResidents.needsResidentPreview(LocationFilters(type = "space"), cached))
        assertFalse(location.needsResidentPreview(LocationFilters(type = "space"), null))
    }

    @Test
    fun sqlContainsPatternEscapesSqlWildcardCharacters() {
        assertEquals("%Space%", "Space".toSqlContainsPattern())
        assertEquals("%50\\%\\_\\\\%", "50%_\\".toSqlContainsPattern())
    }
}

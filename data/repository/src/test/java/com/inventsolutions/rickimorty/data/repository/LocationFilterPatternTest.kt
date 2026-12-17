package com.inventsolutions.rickimorty.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class LocationFilterPatternTest {

    @Test
    fun createsCaseInsensitiveContainsPatternWithoutChangingInputCase() {
        assertEquals("%planet%", "planet".toSqlContainsPattern())
        assertEquals("%DimEnsion C-137%", "DimEnsion C-137".toSqlContainsPattern())
    }

    @Test
    fun escapesSqlLikeWildcardsAndEscapeCharacter() {
        val input = "100%_" + '\\' + " safe"
        val expected = "%100" + '\\' + "%" + '\\' + "_" + '\\' + '\\' + " safe%"
        assertEquals(expected, input.toSqlContainsPattern())
    }
}

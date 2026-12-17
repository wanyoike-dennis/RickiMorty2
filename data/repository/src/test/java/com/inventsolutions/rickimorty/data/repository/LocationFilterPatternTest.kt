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
        assertEquals("%100\\%_\\\\ safe%", "100%_\\ safe".toSqlContainsPattern())
    }
}

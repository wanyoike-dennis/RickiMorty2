package com.inventsolutions.rickimorty.core.database.di

import androidx.sqlite.db.SupportSQLiteDatabase
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertTrue
import org.junit.Test

class DatabaseMigrationTest {

    @Test
    fun migration5To6CreatesRecentlyViewedTableAndIndex() {
        val database = mockk<SupportSQLiteDatabase>(relaxed = true)
        val statements = mutableListOf<String>()
        val statement = slot<String>()
        io.mockk.every { database.execSQL(capture(statement)) } answers {
            statements += statement.captured
        }

        MIGRATION_5_6.migrate(database)

        assertTrue(statements.any { it.contains("CREATE TABLE IF NOT EXISTS recently_viewed") })
        assertTrue(statements.any { it.contains("PRIMARY KEY(itemType, itemId)") })
        assertTrue(statements.any { it.contains("CREATE INDEX IF NOT EXISTS index_recently_viewed_viewedAt") })
        verify(exactly = 2) { database.execSQL(any()) }
    }
}

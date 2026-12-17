package com.inventsolutions.rickimorty.core.database.di

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseMigrationIntegrationTest {

    @Test
    fun migration5To6RunsAgainstSqliteAndPreservesExistingData() {
        val context = RuntimeEnvironment.getApplication()
        val databaseName = "migration-5-6-test.db"
        context.deleteDatabase(databaseName)

        createVersionFiveDatabase(context, databaseName)

        val database = Room.databaseBuilder(
            context,
            RickiMortyDatabase::class.java,
            databaseName
        )
            .addMigrations(MIGRATION_5_6)
            .allowMainThreadQueries()
            .build()

        try {
            val migrated = database.openHelper.writableDatabase

            migrated.query(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'recently_viewed'"
            ).use { assertTrue("recently_viewed table should exist", it.moveToFirst()) }

            migrated.query(
                "SELECT name FROM sqlite_master WHERE type = 'index' AND name = 'index_recently_viewed_viewedAt'"
            ).use { assertTrue("recently_viewed index should exist", it.moveToFirst()) }

            migrated.query("SELECT name FROM locations WHERE id = 1").use {
                assertTrue("Existing location should survive migration", it.moveToFirst())
                assertEquals("Earth", it.getString(0))
            }
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun createVersionFiveDatabase(context: Context, databaseName: String) {
        val legacy = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
        try {
            legacy.execSQL(
                """
                CREATE TABLE characters (
                    id INTEGER NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    status TEXT NOT NULL,
                    species TEXT NOT NULL,
                    type TEXT NOT NULL DEFAULT '',
                    gender TEXT NOT NULL DEFAULT '',
                    imageUrl TEXT NOT NULL,
                    originName TEXT NOT NULL,
                    locationName TEXT NOT NULL,
                    episodeCount INTEGER NOT NULL DEFAULT 0,
                    pageNumber INTEGER NOT NULL DEFAULT 0,
                    pagePosition INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                CREATE TABLE character_remote_keys (
                    queryKey TEXT NOT NULL,
                    characterId INTEGER NOT NULL,
                    previousKey INTEGER,
                    nextKey INTEGER,
                    PRIMARY KEY(queryKey, characterId)
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                CREATE TABLE saved_items (
                    itemType TEXT NOT NULL,
                    itemId INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    imageUrl TEXT NOT NULL,
                    subtitle TEXT NOT NULL,
                    description TEXT NOT NULL,
                    savedAt INTEGER NOT NULL,
                    PRIMARY KEY(itemType, itemId)
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                CREATE TABLE character_query_cache (
                    queryKey TEXT NOT NULL,
                    characterId INTEGER NOT NULL,
                    pageNumber INTEGER NOT NULL,
                    pagePosition INTEGER NOT NULL,
                    PRIMARY KEY(queryKey, characterId)
                )
                """.trimIndent()
            )
            legacy.execSQL(
                "CREATE INDEX index_character_query_cache_queryKey_pageNumber_pagePosition " +
                    "ON character_query_cache(queryKey, pageNumber, pagePosition)"
            )
            legacy.execSQL(
                """
                CREATE TABLE locations (
                    id INTEGER NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    dimension TEXT NOT NULL,
                    residentCount INTEGER NOT NULL,
                    residentSnapshotsJson TEXT NOT NULL,
                    detailsCached INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                CREATE TABLE location_query_cache (
                    queryKey TEXT NOT NULL,
                    locationId INTEGER NOT NULL,
                    pageNumber INTEGER NOT NULL,
                    pagePosition INTEGER NOT NULL,
                    PRIMARY KEY(queryKey, locationId)
                )
                """.trimIndent()
            )
            legacy.execSQL(
                "CREATE INDEX index_location_query_cache_queryKey_pageNumber_pagePosition " +
                    "ON location_query_cache(queryKey, pageNumber, pagePosition)"
            )
            legacy.execSQL(
                """
                CREATE TABLE episodes (
                    id INTEGER NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    airDate TEXT NOT NULL,
                    code TEXT NOT NULL,
                    characterCount INTEGER NOT NULL,
                    characterSnapshotsJson TEXT NOT NULL,
                    detailsCached INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                CREATE TABLE episode_query_cache (
                    queryKey TEXT NOT NULL,
                    episodeId INTEGER NOT NULL,
                    pageNumber INTEGER NOT NULL,
                    pagePosition INTEGER NOT NULL,
                    PRIMARY KEY(queryKey, episodeId)
                )
                """.trimIndent()
            )
            legacy.execSQL(
                "CREATE INDEX index_episode_query_cache_queryKey_pageNumber_pagePosition " +
                    "ON episode_query_cache(queryKey, pageNumber, pagePosition)"
            )
            legacy.execSQL(
                """
                CREATE TABLE cached_page_keys (
                    queryKey TEXT NOT NULL,
                    itemId INTEGER NOT NULL,
                    previousKey INTEGER,
                    nextKey INTEGER,
                    PRIMARY KEY(queryKey, itemId)
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                INSERT INTO locations (
                    id, name, type, dimension, residentCount,
                    residentSnapshotsJson, detailsCached, updatedAt
                ) VALUES (1, 'Earth', 'Planet', 'Dimension C-137', 0, '[]', 0, 100)
                """.trimIndent()
            )
            legacy.version = 5
        } finally {
            legacy.close()
        }
    }
}

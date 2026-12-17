package com.inventsolutions.rickimorty.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.dao.CachedPageKeyDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterQueryCacheDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterRemoteKeyDao
import com.inventsolutions.rickimorty.core.database.dao.EpisodeDao
import com.inventsolutions.rickimorty.core.database.dao.EpisodeQueryCacheDao
import com.inventsolutions.rickimorty.core.database.dao.LocationDao
import com.inventsolutions.rickimorty.core.database.dao.LocationQueryCacheDao
import com.inventsolutions.rickimorty.core.database.dao.SavedItemDao
import com.inventsolutions.rickimorty.core.database.dao.RecentlyViewedDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN type TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE characters ADD COLUMN gender TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE characters ADD COLUMN episodeCount INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE characters ADD COLUMN pageNumber INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE characters ADD COLUMN pagePosition INTEGER NOT NULL DEFAULT 0")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS character_remote_keys (
                queryKey TEXT NOT NULL, characterId INTEGER NOT NULL,
                previousKey INTEGER, nextKey INTEGER,
                PRIMARY KEY(queryKey, characterId)
            )
        """.trimIndent())
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS saved_items (
                itemType TEXT NOT NULL, itemId INTEGER NOT NULL, title TEXT NOT NULL,
                imageUrl TEXT NOT NULL, subtitle TEXT NOT NULL, description TEXT NOT NULL,
                savedAt INTEGER NOT NULL, PRIMARY KEY(itemType, itemId)
            )
        """.trimIndent())
    }
}

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS character_query_cache (
                queryKey TEXT NOT NULL, characterId INTEGER NOT NULL,
                pageNumber INTEGER NOT NULL, pagePosition INTEGER NOT NULL,
                PRIMARY KEY(queryKey, characterId)
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_character_query_cache_queryKey_pageNumber_pagePosition ON character_query_cache(queryKey, pageNumber, pagePosition)")
    }
}

private val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS locations (
                id INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, type TEXT NOT NULL,
                dimension TEXT NOT NULL, residentCount INTEGER NOT NULL,
                residentSnapshotsJson TEXT NOT NULL,
                detailsCached INTEGER NOT NULL, updatedAt INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS location_query_cache (
                queryKey TEXT NOT NULL, locationId INTEGER NOT NULL,
                pageNumber INTEGER NOT NULL, pagePosition INTEGER NOT NULL,
                PRIMARY KEY(queryKey, locationId)
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_location_query_cache_queryKey_pageNumber_pagePosition ON location_query_cache(queryKey, pageNumber, pagePosition)")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS episodes (
                id INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, airDate TEXT NOT NULL,
                code TEXT NOT NULL, characterCount INTEGER NOT NULL,
                characterSnapshotsJson TEXT NOT NULL,
                detailsCached INTEGER NOT NULL, updatedAt INTEGER NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS episode_query_cache (
                queryKey TEXT NOT NULL, episodeId INTEGER NOT NULL,
                pageNumber INTEGER NOT NULL, pagePosition INTEGER NOT NULL,
                PRIMARY KEY(queryKey, episodeId)
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_episode_query_cache_queryKey_pageNumber_pagePosition ON episode_query_cache(queryKey, pageNumber, pagePosition)")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS cached_page_keys (
                queryKey TEXT NOT NULL, itemId INTEGER NOT NULL,
                previousKey INTEGER, nextKey INTEGER,
                PRIMARY KEY(queryKey, itemId)
            )
        """.trimIndent())
    }
}

internal val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS recently_viewed (
                itemType TEXT NOT NULL,
                itemId INTEGER NOT NULL,
                title TEXT NOT NULL,
                subtitle TEXT NOT NULL,
                imageUrl TEXT NOT NULL,
                viewedAt INTEGER NOT NULL,
                PRIMARY KEY(itemType, itemId)
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_recently_viewed_viewedAt ON recently_viewed(viewedAt)")
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RickiMortyDatabase =
        Room.databaseBuilder(context, RickiMortyDatabase::class.java, "rickimorty.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
            .build()

    @Provides fun provideCharacterDao(database: RickiMortyDatabase): CharacterDao = database.characterDao()
    @Provides fun provideCharacterRemoteKeyDao(database: RickiMortyDatabase): CharacterRemoteKeyDao = database.characterRemoteKeyDao()
    @Provides fun provideSavedItemDao(database: RickiMortyDatabase): SavedItemDao = database.savedItemDao()
    @Provides fun provideCharacterQueryCacheDao(database: RickiMortyDatabase): CharacterQueryCacheDao = database.characterQueryCacheDao()
    @Provides fun provideLocationDao(database: RickiMortyDatabase): LocationDao = database.locationDao()
    @Provides fun provideLocationQueryCacheDao(database: RickiMortyDatabase): LocationQueryCacheDao = database.locationQueryCacheDao()
    @Provides fun provideEpisodeDao(database: RickiMortyDatabase): EpisodeDao = database.episodeDao()
    @Provides fun provideEpisodeQueryCacheDao(database: RickiMortyDatabase): EpisodeQueryCacheDao = database.episodeQueryCacheDao()
    @Provides fun provideCachedPageKeyDao(database: RickiMortyDatabase): CachedPageKeyDao = database.cachedPageKeyDao()
    @Provides fun provideRecentlyViewedDao(database: RickiMortyDatabase): RecentlyViewedDao = database.recentlyViewedDao()
}
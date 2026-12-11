package com.inventsolutions.rickimorty.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.dao.CharacterDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterQueryCacheDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterRemoteKeyDao
import com.inventsolutions.rickimorty.core.database.dao.SavedItemDao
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
                queryKey TEXT NOT NULL,
                characterId INTEGER NOT NULL,
                previousKey INTEGER,
                nextKey INTEGER,
                PRIMARY KEY(queryKey, characterId)
            )
        """.trimIndent())
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS saved_items (
                itemType TEXT NOT NULL,
                itemId INTEGER NOT NULL,
                title TEXT NOT NULL,
                imageUrl TEXT NOT NULL,
                subtitle TEXT NOT NULL,
                description TEXT NOT NULL,
                savedAt INTEGER NOT NULL,
                PRIMARY KEY(itemType, itemId)
            )
        """.trimIndent())
    }
}

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS character_query_cache (
                queryKey TEXT NOT NULL,
                characterId INTEGER NOT NULL,
                pageNumber INTEGER NOT NULL,
                pagePosition INTEGER NOT NULL,
                PRIMARY KEY(queryKey, characterId)
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_character_query_cache_queryKey_pageNumber_pagePosition ON character_query_cache(queryKey, pageNumber, pagePosition)")
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RickiMortyDatabase =
        Room.databaseBuilder(context, RickiMortyDatabase::class.java, "rickimorty.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides
    fun provideCharacterDao(database: RickiMortyDatabase): CharacterDao = database.characterDao()

    @Provides
    fun provideCharacterRemoteKeyDao(database: RickiMortyDatabase): CharacterRemoteKeyDao =
        database.characterRemoteKeyDao()

    @Provides
    fun provideSavedItemDao(database: RickiMortyDatabase): SavedItemDao = database.savedItemDao()

    @Provides
    fun provideCharacterQueryCacheDao(database: RickiMortyDatabase): CharacterQueryCacheDao = database.characterQueryCacheDao()
}
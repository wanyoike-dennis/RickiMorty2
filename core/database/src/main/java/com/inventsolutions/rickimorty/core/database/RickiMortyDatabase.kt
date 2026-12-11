package com.inventsolutions.rickimorty.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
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
import com.inventsolutions.rickimorty.core.database.entity.CachedPageKeyEntity
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import com.inventsolutions.rickimorty.core.database.entity.CharacterQueryEntity
import com.inventsolutions.rickimorty.core.database.entity.CharacterRemoteKeyEntity
import com.inventsolutions.rickimorty.core.database.entity.EpisodeEntity
import com.inventsolutions.rickimorty.core.database.entity.EpisodeQueryEntity
import com.inventsolutions.rickimorty.core.database.entity.LocationEntity
import com.inventsolutions.rickimorty.core.database.entity.LocationQueryEntity
import com.inventsolutions.rickimorty.core.database.entity.SavedItemEntity
import com.inventsolutions.rickimorty.core.database.entity.RecentlyViewedEntity

@Database(
    entities = [
        CharacterEntity::class, CharacterRemoteKeyEntity::class, SavedItemEntity::class,
        CharacterQueryEntity::class, LocationEntity::class, LocationQueryEntity::class,
        EpisodeEntity::class, EpisodeQueryEntity::class, CachedPageKeyEntity::class, RecentlyViewedEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class RickiMortyDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun characterQueryCacheDao(): CharacterQueryCacheDao
    abstract fun characterRemoteKeyDao(): CharacterRemoteKeyDao
    abstract fun savedItemDao(): SavedItemDao
    abstract fun locationDao(): LocationDao
    abstract fun locationQueryCacheDao(): LocationQueryCacheDao
    abstract fun episodeDao(): EpisodeDao
    abstract fun episodeQueryCacheDao(): EpisodeQueryCacheDao
    abstract fun cachedPageKeyDao(): CachedPageKeyDao
    abstract fun recentlyViewedDao(): RecentlyViewedDao
}
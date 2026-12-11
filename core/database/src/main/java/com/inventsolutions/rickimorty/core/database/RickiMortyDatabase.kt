package com.inventsolutions.rickimorty.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.inventsolutions.rickimorty.core.database.dao.CharacterDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterQueryCacheDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterRemoteKeyDao
import com.inventsolutions.rickimorty.core.database.dao.SavedItemDao
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import com.inventsolutions.rickimorty.core.database.entity.CharacterQueryEntity
import com.inventsolutions.rickimorty.core.database.entity.CharacterRemoteKeyEntity
import com.inventsolutions.rickimorty.core.database.entity.SavedItemEntity

@Database(
    entities = [CharacterEntity::class, CharacterRemoteKeyEntity::class, SavedItemEntity::class, CharacterQueryEntity::class],
    version = 4,
    exportSchema = true
)
abstract class RickiMortyDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun characterQueryCacheDao(): CharacterQueryCacheDao
    abstract fun characterRemoteKeyDao(): CharacterRemoteKeyDao
    abstract fun savedItemDao(): SavedItemDao
}
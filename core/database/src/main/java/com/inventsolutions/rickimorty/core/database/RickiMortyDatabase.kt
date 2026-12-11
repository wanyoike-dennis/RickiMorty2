package com.inventsolutions.rickimorty.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.inventsolutions.rickimorty.core.database.dao.CharacterDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterRemoteKeyDao
import com.inventsolutions.rickimorty.core.database.dao.SavedItemDao
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import com.inventsolutions.rickimorty.core.database.entity.CharacterRemoteKeyEntity
import com.inventsolutions.rickimorty.core.database.entity.SavedItemEntity

@Database(
    entities = [CharacterEntity::class, CharacterRemoteKeyEntity::class, SavedItemEntity::class],
    version = 3,
    exportSchema = true
)
abstract class RickiMortyDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun characterRemoteKeyDao(): CharacterRemoteKeyDao
    abstract fun savedItemDao(): SavedItemDao
}
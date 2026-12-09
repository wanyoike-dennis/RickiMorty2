package com.inventsolutions.rickimorty.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.inventsolutions.rickimorty.core.database.dao.CharacterDao
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity

@Database(
    entities = [CharacterEntity::class],
    version = 1,
    exportSchema = true
)
abstract class RickiMortyDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
}

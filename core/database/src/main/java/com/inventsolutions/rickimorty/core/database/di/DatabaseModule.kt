package com.inventsolutions.rickimorty.core.database.di

import android.content.Context
import androidx.room.Room
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.dao.CharacterDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): RickiMortyDatabase = Room.databaseBuilder(
        context,
        RickiMortyDatabase::class.java,
        "rickimorty.db"
    ).build()

    @Provides
    fun provideCharacterDao(database: RickiMortyDatabase): CharacterDao =
        database.characterDao()
}

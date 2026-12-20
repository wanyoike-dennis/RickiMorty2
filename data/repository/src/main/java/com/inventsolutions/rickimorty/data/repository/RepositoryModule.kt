package com.inventsolutions.rickimorty.data.repository

import com.inventsolutions.rickimorty.domain.repository.CharacterRepository
import com.inventsolutions.rickimorty.domain.repository.SavedItemsRepository
import com.inventsolutions.rickimorty.domain.repository.RecentlyViewedRepository
import com.inventsolutions.rickimorty.domain.repository.DiscoveryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindCharacterRepository(
        implementation: CharacterRepositoryImpl
    ): CharacterRepository

    @Binds
    @Singleton
    abstract fun bindSavedItemsRepository(
        implementation: SavedItemsRepositoryImpl
    ): SavedItemsRepository

    @Binds
    @Singleton
    abstract fun bindRecentlyViewedRepository(
        implementation: RecentlyViewedRepositoryImpl
    ): RecentlyViewedRepository

    @Binds
    @Singleton
    abstract fun bindDiscoveryRepository(
        implementation: DiscoveryRepositoryImpl
    ): DiscoveryRepository
}
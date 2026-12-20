package com.inventsolutions.rickimorty.data.repository
import com.inventsolutions.rickimorty.domain.repository.EpisodeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
@Module
@InstallIn(SingletonComponent::class)
abstract class EpisodeRepositoryModule {
    @Binds @Singleton
    abstract fun bindEpisodeRepository(implementation: EpisodeRepositoryImpl): EpisodeRepository
}

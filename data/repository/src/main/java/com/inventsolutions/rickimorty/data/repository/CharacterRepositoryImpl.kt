package com.inventsolutions.rickimorty.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.data.local.CharacterLocalDataSource
import com.inventsolutions.rickimorty.data.mapper.toDomain
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.domain.model.Character
import com.inventsolutions.rickimorty.domain.model.CharacterFilters
import com.inventsolutions.rickimorty.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi,
    private val database: RickiMortyDatabase,
    private val localDataSource: CharacterLocalDataSource
) : CharacterRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun getCharacters(filters: CharacterFilters): Flow<PagingData<Character>> =
        Pager(
            config = PagingConfig(
                pageSize = NETWORK_PAGE_SIZE,
                initialLoadSize = NETWORK_PAGE_SIZE,
                enablePlaceholders = false
            ),
            remoteMediator = CharacterRemoteMediator(api, database, filters),
            pagingSourceFactory = {
                localDataSource.pagingSource(
                    name = filters.name.trim(),
                    status = filters.status,
                    species = filters.species,
                    gender = filters.gender
                )
            }
        ).flow.map { pagingData -> pagingData.map { it.toDomain() } }

    private companion object {
        const val NETWORK_PAGE_SIZE = 20
    }
}
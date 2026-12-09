package com.inventsolutions.rickimorty.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import com.inventsolutions.rickimorty.core.database.entity.CharacterRemoteKeyEntity
import com.inventsolutions.rickimorty.data.mapper.toEntity
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.domain.model.CharacterFilters
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class CharacterRemoteMediator(
    private val api: RickAndMortyApi,
    private val database: RickiMortyDatabase,
    private val filters: CharacterFilters
) : RemoteMediator<Int, CharacterEntity>() {

    private val characterDao = database.characterDao()
    private val remoteKeyDao = database.characterRemoteKeyDao()
    private val queryKey = filters.cacheKey()

    override suspend fun initialize(): InitializeAction =
        InitializeAction.LAUNCH_INITIAL_REFRESH

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, CharacterEntity>
    ): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> 1
            LoadType.PREPEND -> {
                val firstItem = state.firstItemOrNull()
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                val key = remoteKeyDao.remoteKey(queryKey, firstItem.id)
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                key.previousKey
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
            }
            LoadType.APPEND -> {
                val lastItem = state.lastItemOrNull()
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                val key = remoteKeyDao.remoteKey(queryKey, lastItem.id)
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                key.nextKey
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
            }
        }

        return try {
            val response = api.getCharacters(
                page = page,
                name = filters.name.trim().takeIf(String::isNotEmpty),
                status = filters.status,
                species = filters.species,
                gender = filters.gender
            )
            val endReached = response.info.next == null

            database.withTransactionCompat {
                if (loadType == LoadType.REFRESH) {
                    remoteKeyDao.clearKeys(queryKey)
                    characterDao.clearCharactersForQuery(
                        name = filters.name.trim(),
                        status = filters.status,
                        species = filters.species,
                        gender = filters.gender
                    )
                }

                val previousKey = if (page == 1) null else page - 1
                val nextKey = if (endReached) null else page + 1
                val entities = response.results.map { it.toEntity() }
                remoteKeyDao.insertKeys(
                    entities.map { CharacterRemoteKeyEntity(queryKey, it.id, previousKey, nextKey) }
                )
                characterDao.upsertCharacters(entities)
            }

            MediatorResult.Success(endOfPaginationReached = endReached)
        } catch (exception: HttpException) {
            if (exception.code() == 404 && loadType == LoadType.REFRESH) {
                database.withTransactionCompat {
                    remoteKeyDao.clearKeys(queryKey)
                    characterDao.clearCharactersForQuery(
                        name = filters.name.trim(),
                        status = filters.status,
                        species = filters.species,
                        gender = filters.gender
                    )
                }
                MediatorResult.Success(endOfPaginationReached = true)
            } else {
                MediatorResult.Error(exception)
            }
        } catch (exception: IOException) {
            MediatorResult.Error(exception)
        } catch (exception: Exception) {
            MediatorResult.Error(exception)
        }
    }
}
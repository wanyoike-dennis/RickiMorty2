package com.inventsolutions.rickimorty.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.entity.CachedPageKeyEntity
import com.inventsolutions.rickimorty.core.database.entity.LocationEntity
import com.inventsolutions.rickimorty.core.database.entity.LocationQueryEntity
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.domain.model.Location
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class LocationRemoteMediator(
    private val api: RickAndMortyApi,
    private val database: RickiMortyDatabase,
    private val filters: LocationFilters
) : RemoteMediator<Int, LocationEntity>() {
    private val queryKey = listOf("location", filters.name.trim().lowercase(), filters.type.orEmpty().lowercase(), filters.dimension.orEmpty().lowercase()).joinToString("|")
    private val locations = database.locationDao()
    private val queryCache = database.locationQueryCacheDao()
    private val keys = database.cachedPageKeyDao()

    override suspend fun initialize(): InitializeAction {
        val cachedAt = locations.latestCachedAt(queryKey)
        val isFresh = cachedAt != null && System.currentTimeMillis() - cachedAt < CACHE_TTL_MS
        return if (isFresh) InitializeAction.SKIP_INITIAL_REFRESH else InitializeAction.LAUNCH_INITIAL_REFRESH
    }

    override suspend fun load(loadType: LoadType, state: PagingState<Int, LocationEntity>): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> 1
            LoadType.PREPEND -> {
                val first = state.firstItemOrNull() ?: return MediatorResult.Success(true)
                keys.get(queryKey, first.id)?.previousKey ?: return MediatorResult.Success(true)
            }
            LoadType.APPEND -> {
                val last = state.lastItemOrNull() ?: return MediatorResult.Success(true)
                keys.get(queryKey, last.id)?.nextKey ?: return MediatorResult.Success(true)
            }
        }
        return try {
            val response = api.getLocations(
                page = page,
                name = filters.name.trim().takeIf(String::isNotBlank),
                type = filters.type,
                dimension = filters.dimension
            )
            val endReached = response.info.next == null
            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    keys.clear(queryKey)
                    queryCache.clear(queryKey)
                }
                val existing = locations.getByIds(response.results.map { it.id }).associateBy { it.id }
                val now = System.currentTimeMillis()
                val entities = response.results.map { dto ->
                    val cached = existing[dto.id]
                    LocationEntity(
                        id = dto.id,
                        name = dto.name,
                        type = dto.type,
                        dimension = dto.dimension,
                        residentCount = dto.residents.size,
                        residentSnapshotsJson = cached?.residentSnapshotsJson ?: "[]",
                        detailsCached = cached?.detailsCached ?: false,
                        updatedAt = now
                    )
                }
                locations.upsertAll(entities)
                queryCache.upsert(entities.mapIndexed { index, item ->
                    LocationQueryEntity(queryKey, item.id, page, index)
                })
                keys.insertAll(entities.map { item ->
                    CachedPageKeyEntity(queryKey, item.id, if (page == 1) null else page - 1, if (endReached) null else page + 1)
                })
            }
            MediatorResult.Success(endReached)
        } catch (exception: HttpException) {
            if (exception.response()?.raw()?.code == 404 && loadType == LoadType.REFRESH) {
                database.withTransaction { keys.clear(queryKey); queryCache.clear(queryKey) }
                MediatorResult.Success(true)
            } else MediatorResult.Error(exception)
        } catch (exception: IOException) {
            MediatorResult.Error(exception)
        } catch (exception: Exception) {
            MediatorResult.Error(exception)
        }
    }

    private companion object {
        const val CACHE_TTL_MS = 24L * 60L * 60L * 1000L
    }
}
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
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.LocationDto
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class LocationRemoteMediator(
    private val api: RickAndMortyApi,
    private val database: RickiMortyDatabase,
    private val filters: LocationFilters,
    private val json: Json = Json
) : RemoteMediator<Int, LocationEntity>() {
    private val queryKey = listOf(
        "location",
        filters.name.trim().lowercase(),
        filters.type.orEmpty().trim().lowercase(),
        filters.dimension.orEmpty().trim().lowercase()
    ).joinToString("|")
    private val locations = database.locationDao()
    private val queryCache = database.locationQueryCacheDao()
    private val keys = database.cachedPageKeyDao()

    override suspend fun initialize(): InitializeAction = InitializeAction.LAUNCH_INITIAL_REFRESH

    override suspend fun load(loadType: LoadType, state: PagingState<Int, LocationEntity>): MediatorResult {
        var page = when (loadType) {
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
            var endReached: Boolean
            var matchingLocationsFound: Boolean
            do {
                val response = api.getLocations(
                    page = page,
                    name = filters.name.trim().takeIf(String::isNotBlank),
                    // The API treats type and dimension as exact filters. Apply those
                    // two filters locally so partial searches behave the same online/offline.
                    type = null,
                    dimension = null
                )
                endReached = response.info.next == null
                matchingLocationsFound = response.results.any { it.matchesPartialFilters(filters) }

                // Reuse existing resident snapshots and only resolve previews for locations
                // that match the active filters and have no cached previews yet.
                val existing = locations.getByIds(response.results.map { it.id }).associateBy { it.id }
                val previewIds = response.results
                    .asSequence()
                    .filter { it.needsResidentPreview(filters, existing[it.id]) }
                    .flatMap { it.residents.asSequence().take(3) }
                    .mapNotNull { it.substringAfterLast('/').toIntOrNull() }
                    .distinct()
                    .toList()
                val previewCharacters = if (previewIds.isEmpty()) emptyMap() else try {
                    val previewResponse = api.getCharactersByIds(previewIds.joinToString(","))
                    val previewDtos = when (previewResponse) {
                        is JsonArray -> previewResponse.map { json.decodeFromJsonElement<CharacterDto>(it) }
                        is JsonObject -> listOf(json.decodeFromJsonElement<CharacterDto>(previewResponse))
                        else -> emptyList()
                    }
                    previewDtos.associateBy { it.id }
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    emptyMap()
                }

                database.withTransaction {
                    if (loadType == LoadType.REFRESH && page == 1) {
                        keys.clear(queryKey)
                        queryCache.clear(queryKey)
                    }
                    val now = System.currentTimeMillis()
                    val entities = response.results.map { dto ->
                        val cached = existing[dto.id]
                        LocationEntity(
                            id = dto.id,
                            name = dto.name,
                            type = dto.type,
                            dimension = dto.dimension,
                            residentCount = dto.residents.size,
                            residentSnapshotsJson = cached?.residentSnapshotsJson?.takeIf { it != "[]" }
                                ?: json.encodeToString(
                                    dto.residents.take(3).mapNotNull { url ->
                                        url.substringAfterLast('/').toIntOrNull()?.let(previewCharacters::get)
                                    }
                                ),
                            detailsCached = cached?.detailsCached ?: false,
                            updatedAt = now
                        )
                    }
                    locations.upsertAll(entities)
                    queryCache.upsert(entities.mapIndexed { index, item ->
                        LocationQueryEntity(queryKey, item.id, page, index)
                    })
                    keys.insertAll(entities.map { item ->
                        CachedPageKeyEntity(
                            queryKey,
                            item.id,
                            if (page == 1) null else page - 1,
                            if (endReached) null else page + 1
                        )
                    })
                }

                if (!endReached && !matchingLocationsFound && loadType != LoadType.PREPEND) page++
            } while (loadType != LoadType.PREPEND && !endReached && !matchingLocationsFound)

            MediatorResult.Success(endReached || loadType == LoadType.PREPEND)
        } catch (cancellation: CancellationException) {
            throw cancellation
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
}

internal fun LocationDto.needsResidentPreview(
    filters: LocationFilters,
    cached: LocationEntity?
): Boolean =
    matchesPartialFilters(filters) &&
        residents.isNotEmpty() &&
        cached?.residentSnapshotsJson.isNullOrBlank().not() &&
        cached?.residentSnapshotsJson == "[]"

internal fun LocationDto.matchesPartialFilters(filters: LocationFilters): Boolean {
    // Copy cross-module properties into local vals so Kotlin can safely smart-cast them.
    val typeFilter = filters.type
    val dimensionFilter = filters.dimension

    val typeMatches = typeFilter.isNullOrBlank() ||
        type.contains(typeFilter.trim(), ignoreCase = true)
    val dimensionMatches = dimensionFilter.isNullOrBlank() ||
        dimension.contains(dimensionFilter.trim(), ignoreCase = true)
    return typeMatches && dimensionMatches
}

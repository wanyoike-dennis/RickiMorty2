package com.inventsolutions.rickimorty.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.entity.LocationEntity
import com.inventsolutions.rickimorty.data.mapper.toDetails
import com.inventsolutions.rickimorty.data.mapper.toResidentCharacter
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.domain.model.Location
import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import com.inventsolutions.rickimorty.domain.repository.LocationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi,
    private val json: Json,
    private val database: RickiMortyDatabase
) : LocationRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun getLocations(filters: LocationFilters): Flow<PagingData<Location>> =
        Pager(
            config = PagingConfig(pageSize = NETWORK_PAGE_SIZE, initialLoadSize = NETWORK_PAGE_SIZE, enablePlaceholders = false),
            remoteMediator = LocationRemoteMediator(api, database, filters, json),
            pagingSourceFactory = {
                val queryKey = listOf("location", filters.name.trim().lowercase(), filters.type.orEmpty().trim().lowercase(), filters.dimension.orEmpty().trim().lowercase()).joinToString("|")
                database.locationDao().pagingSource(
                    queryKey = queryKey,
                    namePattern = filters.name.trim().toSqlContainsPattern(),
                    typePattern = filters.type?.trim()?.takeIf(String::isNotBlank)?.toSqlContainsPattern(),
                    dimensionPattern = filters.dimension?.trim()?.takeIf(String::isNotBlank)?.toSqlContainsPattern()
                )
            }
        ).flow.map { data -> data.map { it.toDomain() } }

    override suspend fun getLocationDetails(locationId: Int): LocationDetails {
        try {
            val location = api.getLocation(locationId)
            val residentIds = location.residents.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
            val previous = database.locationDao().getById(location.id)
            val fetchedResidentDtos = if (residentIds.isEmpty()) emptyList() else try {
                val response = api.getCharactersByIds(residentIds.joinToString(","))
                val dtos = when (response) {
                    is JsonArray -> response.map { json.decodeFromJsonElement<CharacterDto>(it) }
                    is JsonObject -> listOf(json.decodeFromJsonElement<CharacterDto>(response))
                    else -> emptyList()
                }
                val byId = dtos.associateBy { it.id }
                residentIds.mapNotNull(byId::get)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                emptyList()
            }
            val hasCompleteResidents = fetchedResidentDtos.size == residentIds.size
            val cachedResidents = if (hasCompleteResidents) emptyList() else runCatching {
                json.decodeFromString<List<CharacterDto>>(previous?.residentSnapshotsJson ?: "[]")
            }.getOrDefault(emptyList())
            val residentDtos = if (hasCompleteResidents) fetchedResidentDtos else cachedResidents
            database.locationDao().upsert(
                LocationEntity(
                    id = location.id,
                    name = location.name,
                    type = location.type,
                    dimension = location.dimension,
                    residentCount = location.residents.size,
                    residentSnapshotsJson = if (hasCompleteResidents) json.encodeToString(residentDtos)
                        else previous?.residentSnapshotsJson ?: "[]",
                    detailsCached = hasCompleteResidents || previous?.detailsCached == true,
                    updatedAt = System.currentTimeMillis()
                )
            )
            return location.toDetails(residentDtos.map { it.toResidentCharacter() }).copy(isPartial = !hasCompleteResidents)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            val cached = database.locationDao().getById(locationId)
            if (cached != null) {
                val residents = runCatching {
                    json.decodeFromString<List<CharacterDto>>(cached.residentSnapshotsJson)
                }.getOrDefault(emptyList())
                return LocationDetails(
                    id = cached.id,
                    name = cached.name,
                    type = cached.type,
                    dimension = cached.dimension,
                    residents = residents.map { it.toResidentCharacter() },
                    isOfflineSnapshot = true,
                    isPartial = residents.size < cached.residentCount
                )
            }
            throw exception
        }
    }

    private fun LocationEntity.toDomain(): Location {
        val previews = runCatching {
            json.decodeFromString<List<CharacterDto>>(residentSnapshotsJson)
                .map { it.toResidentCharacter() }
                .take(3)
        }.getOrDefault(emptyList())
        return Location(id, name, type, dimension, residentCount, previews)
    }

    private companion object {
        const val NETWORK_PAGE_SIZE = 20
    }
}

internal fun String.toSqlContainsPattern(): String = buildString {
    append('%')
    for (character in this@toSqlContainsPattern) {
        if (character == '\\' || character == '%' || character == '_') append('\\')
        append(character)
    }
    append('%')
}

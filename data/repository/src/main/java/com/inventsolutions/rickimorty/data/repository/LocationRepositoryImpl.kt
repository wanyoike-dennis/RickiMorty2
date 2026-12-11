package com.inventsolutions.rickimorty.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.inventsolutions.rickimorty.data.mapper.toDetails
import com.inventsolutions.rickimorty.data.mapper.toDomain
import com.inventsolutions.rickimorty.data.mapper.toResidentCharacter
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.domain.model.Location
import com.inventsolutions.rickimorty.domain.model.LocationDetails
import com.inventsolutions.rickimorty.domain.model.LocationFilters
import com.inventsolutions.rickimorty.domain.repository.LocationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import retrofit2.HttpException
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi,
    private val json: Json
) : LocationRepository {

    override fun getLocations(filters: LocationFilters): Flow<PagingData<Location>> =
        Pager(
            config = PagingConfig(
                pageSize = NETWORK_PAGE_SIZE,
                initialLoadSize = NETWORK_PAGE_SIZE,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                LocationPagingSource(api, filters)
            }
        ).flow

    override suspend fun getLocationDetails(locationId: Int): LocationDetails {
        val location = api.getLocation(locationId)
        val residentIds = location.residents.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
        val residents = if (residentIds.isEmpty()) {
            emptyList()
        } else {
            val response = api.getCharactersByIds(residentIds.joinToString(","))
            val characters = when (response) {
                is JsonArray -> response.map { json.decodeFromJsonElement<CharacterDto>(it) }
                is JsonObject -> listOf(json.decodeFromJsonElement<CharacterDto>(response))
                else -> emptyList()
            }
            val byId = characters.associateBy { it.id }
            residentIds.mapNotNull { id -> byId[id]?.toResidentCharacter() }
        }
        return location.toDetails(residents)
    }

    private class LocationPagingSource(
        private val api: RickAndMortyApi,
        private val filters: LocationFilters
    ) : PagingSource<Int, Location>() {
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Location> {
            val page = params.key ?: 1
            return try {
                val response = api.getLocations(
                    page = page,
                    name = filters.name.trim().takeIf(String::isNotBlank),
                    type = filters.type,
                    dimension = filters.dimension
                )
                LoadResult.Page(
                    data = response.results.map { it.toDomain() },
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (response.info.next == null) null else page + 1
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: HttpException) {
                if (exception.response()?.raw()?.code == 404) {
                    LoadResult.Page(
                        data = emptyList(),
                        prevKey = null,
                        nextKey = null
                    )
                } else {
                    LoadResult.Error(exception)
                }
            } catch (exception: Exception) {
                LoadResult.Error(exception)
            }
        }

        override fun getRefreshKey(state: PagingState<Int, Location>): Int? =
            state.anchorPosition?.let { anchor ->
                state.closestPageToPosition(anchor)?.let { page ->
                    page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
                }
            }
    }

    private companion object {
        const val NETWORK_PAGE_SIZE = 20
    }
}

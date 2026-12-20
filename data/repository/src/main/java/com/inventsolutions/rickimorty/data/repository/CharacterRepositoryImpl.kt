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
import com.inventsolutions.rickimorty.data.remote.dto.EpisodeDto
import com.inventsolutions.rickimorty.domain.model.Character
import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.model.CharacterFilters
import com.inventsolutions.rickimorty.domain.model.EpisodeAppearance
import com.inventsolutions.rickimorty.domain.model.ResidentCharacter
import com.inventsolutions.rickimorty.domain.repository.CharacterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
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
                    queryKey = filters.cacheKey(),
                    name = filters.name.trim(),
                    status = filters.status,
                    species = filters.species,
                    gender = filters.gender
                )
            }
        ).flow.map { pagingData -> pagingData.map { it.toDomain() } }

    override suspend fun getCharacterDetails(characterId: Int): CharacterDetails {
        try {
            val character = api.getCharacter(characterId)
            val episodeIds = character.episode.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
            val episodes = if (episodeIds.isEmpty()) {
                emptyList()
            } else {
                try {
                    val response = api.getEpisodes(episodeIds.joinToString(","))
                    val episodeJson = Json { ignoreUnknownKeys = true }
                    val episodeDtos = when (response) {
                        is JsonArray -> response.map { episodeJson.decodeFromJsonElement<EpisodeDto>(it) }
                        is JsonObject -> listOf(episodeJson.decodeFromJsonElement<EpisodeDto>(response))
                        else -> emptyList()
                    }
                    val episodesById = episodeDtos.associateBy { it.id }
                    episodeIds.mapNotNull { id ->
                        episodesById[id]?.let { EpisodeAppearance(it.id, it.name, it.episode, it.air_date) }
                    }
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    emptyList()
                }
            }

            val hasCompleteEpisodes = episodes.size == episodeIds.size
            val sameLocationCharacters = try {
                val locationId = character.location.url.substringAfterLast('/').toIntOrNull()
                if (locationId == null) emptyList() else {
                    val location = api.getLocation(locationId)
                    val residentIds = location.residents.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
                        .filterNot { it == character.id }
                    if (residentIds.isEmpty()) emptyList() else {
                        val response = api.getCharactersByIds(residentIds.joinToString(","))
                        val residentJson = Json { ignoreUnknownKeys = true }
                        val residentDtos = when (response) {
                            is JsonArray -> response.map { residentJson.decodeFromJsonElement<com.inventsolutions.rickimorty.data.remote.dto.CharacterDto>(it) }
                            is JsonObject -> listOf(residentJson.decodeFromJsonElement<com.inventsolutions.rickimorty.data.remote.dto.CharacterDto>(response))
                            else -> emptyList()
                        }
                        val residentsById = residentDtos.associateBy { it.id }
                        residentIds.mapNotNull { id ->
                            residentsById[id]?.let { resident ->
                                ResidentCharacter(resident.id, resident.name, resident.status, resident.species, resident.image)
                            }
                        }
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                emptyList()
            }
            return CharacterDetails(                id = character.id,
                name = character.name,
                status = character.status,
                species = character.species,
                type = character.type,
                gender = character.gender,
                imageUrl = character.image,
                originName = character.origin.name,
                locationName = character.location.name,
                episodeAppearances = episodes,
                isPartial = !hasCompleteEpisodes,
                originId = character.origin.url.substringAfterLast('/').toIntOrNull(),
                locationId = character.location.url.substringAfterLast('/').toIntOrNull(),
                sameLocationCharacters = sameLocationCharacters
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            val cached = database.characterDao().getCharacter(characterId)
            if (cached != null) {
                return CharacterDetails(
                    id = cached.id,
                    name = cached.name,
                    status = cached.status,
                    species = cached.species,
                    type = cached.type,
                    gender = cached.gender,
                    imageUrl = cached.imageUrl,
                    originName = cached.originName,
                    locationName = cached.locationName,
                    episodeAppearances = emptyList(),
                    isOfflineSnapshot = true
                )
            }
            throw exception
        }
    }

    private companion object {
        const val NETWORK_PAGE_SIZE = 20
    }
}

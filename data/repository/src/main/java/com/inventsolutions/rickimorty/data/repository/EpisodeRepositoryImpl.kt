package com.inventsolutions.rickimorty.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.entity.EpisodeEntity
import com.inventsolutions.rickimorty.data.mapper.toDetails
import com.inventsolutions.rickimorty.data.mapper.toEpisodeCharacter
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.domain.model.Episode
import com.inventsolutions.rickimorty.domain.model.EpisodeDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeFilters
import com.inventsolutions.rickimorty.domain.repository.EpisodeRepository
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

class EpisodeRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi,
    private val json: Json,
    private val database: RickiMortyDatabase
) : EpisodeRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun getEpisodes(filters: EpisodeFilters): Flow<PagingData<Episode>> =
        Pager(
            config = PagingConfig(pageSize = NETWORK_PAGE_SIZE, initialLoadSize = NETWORK_PAGE_SIZE, enablePlaceholders = false),
            remoteMediator = EpisodeRemoteMediator(api, database, filters),
            pagingSourceFactory = {
                val queryKey = listOf("episode", filters.name.trim().lowercase(), filters.seasonCode.orEmpty().lowercase()).joinToString("|")
                database.episodeDao().pagingSource(queryKey, filters.name.trim(), filters.seasonCode)
            }
        ).flow.map { data -> data.map { it.toDomain() } }

    override suspend fun getEpisodeDetails(episodeId: Int): EpisodeDetails {
        try {
            val episode = api.getEpisode(episodeId)
            val characterIds = episode.characters.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
            val previous = database.episodeDao().getById(episode.id)
            val fetchedCharacterDtos = if (characterIds.isEmpty()) emptyList() else try {
                val response = api.getCharactersByIds(characterIds.joinToString(","))
                val dtos = when (response) {
                    is JsonArray -> response.map { json.decodeFromJsonElement<CharacterDto>(it) }
                    is JsonObject -> listOf(json.decodeFromJsonElement<CharacterDto>(response))
                    else -> emptyList()
                }
                val byId = dtos.associateBy { it.id }
                characterIds.mapNotNull(byId::get)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                emptyList()
            }
            val hasCompleteCharacters = fetchedCharacterDtos.size == characterIds.size
            val cachedCharacters = if (hasCompleteCharacters) emptyList() else runCatching {
                json.decodeFromString<List<CharacterDto>>(previous?.characterSnapshotsJson ?: "[]")
            }.getOrDefault(emptyList())
            val characterDtos = if (hasCompleteCharacters) fetchedCharacterDtos else cachedCharacters
            database.episodeDao().upsert(
                EpisodeEntity(
                    id = episode.id,
                    name = episode.name,
                    airDate = episode.air_date,
                    code = episode.episode,
                    characterCount = episode.characters.size,
                    characterSnapshotsJson = if (hasCompleteCharacters) json.encodeToString(characterDtos)
                        else previous?.characterSnapshotsJson ?: "[]",
                    detailsCached = hasCompleteCharacters || previous?.detailsCached == true,
                    updatedAt = System.currentTimeMillis()
                )
            )
            return episode.toDetails(characterDtos.map { it.toEpisodeCharacter() }).copy(isPartial = !hasCompleteCharacters)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            val cached = database.episodeDao().getById(episodeId)
            if (cached != null) {
                val characters = runCatching {
                    json.decodeFromString<List<CharacterDto>>(cached.characterSnapshotsJson)
                }.getOrDefault(emptyList())
                return EpisodeDetails(
                    id = cached.id,
                    name = cached.name,
                    airDate = cached.airDate,
                    code = cached.code,
                    characters = characters.map { it.toEpisodeCharacter() },
                    isOfflineSnapshot = true
                )
            }
            throw exception
        }
    }

    private fun EpisodeEntity.toDomain() = Episode(id, name, airDate, code)

    private companion object {
        const val NETWORK_PAGE_SIZE = 20
    }
}

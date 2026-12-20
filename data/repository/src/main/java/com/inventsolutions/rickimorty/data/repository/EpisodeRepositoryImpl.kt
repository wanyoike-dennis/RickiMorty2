package com.inventsolutions.rickimorty.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.inventsolutions.rickimorty.core.database.RickiMortyDatabase
import com.inventsolutions.rickimorty.core.database.dao.EpisodeDao
import com.inventsolutions.rickimorty.core.database.entity.EpisodeEntity
import com.inventsolutions.rickimorty.data.mapper.toDomain
import com.inventsolutions.rickimorty.data.mapper.toEpisodeCharacter
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.domain.model.Episode
import com.inventsolutions.rickimorty.domain.model.EpisodeCharacter
import com.inventsolutions.rickimorty.domain.model.EpisodeDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeFilters
import com.inventsolutions.rickimorty.domain.repository.EpisodeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import retrofit2.HttpException
import javax.inject.Inject

class EpisodeRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi,
    private val json: Json,
    database: RickiMortyDatabase
) : EpisodeRepository {
    private val episodeDao: EpisodeDao = database.episodeDao()

    override fun getEpisodes(filters: EpisodeFilters): Flow<PagingData<Episode>> = Pager(
        config = PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false),
        pagingSourceFactory = { EpisodePagingSource(api, filters) }
    ).flow

    override suspend fun getEpisodeDetails(episodeId: Int): EpisodeDetails {
        val cached = episodeDao.getById(episodeId)
        val episode = try {
            api.getEpisode(episodeId)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            cached?.takeIf { it.detailsCached }?.let { return it.toOfflineDetails() }
            throw exception
        }

        val characterIds = episode.characters.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
        val charactersResult = try {
            if (characterIds.isEmpty()) emptyList()
            else {
                val response = api.getCharactersByIds(characterIds.joinToString(","))
                val dtos = when (response) {
                    is JsonArray -> response.map { json.decodeFromJsonElement<CharacterDto>(it) }
                    is JsonObject -> listOf(json.decodeFromJsonElement<CharacterDto>(response))
                    else -> emptyList()
                }
                val byId = dtos.associateBy { it.id }
                characterIds.mapNotNull { id -> byId[id] }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }

        val isPartial = charactersResult == null
        val characters = charactersResult?.map { it.toEpisodeCharacter() }
            ?: cached?.takeIf { it.detailsCached }?.decodeCharacters().orEmpty()

        val snapshotJson = charactersResult?.let { json.encodeToString(it) }
            ?: cached?.characterSnapshotsJson
            ?: "[]"
        episodeDao.upsert(
            EpisodeEntity(
                id = episode.id,
                name = episode.name,
                airDate = episode.air_date,
                code = episode.episode,
                characterCount = episode.characters.size,
                characterSnapshotsJson = snapshotJson,
                detailsCached = true,
                updatedAt = System.currentTimeMillis()
            )
        )

        return EpisodeDetails(
            id = episode.id,
            name = episode.name,
            airDate = episode.air_date,
            code = episode.episode,
            characters = characters,
            isOfflineSnapshot = false,
            isPartial = isPartial
        )
    }

    private fun EpisodeEntity.toOfflineDetails(): EpisodeDetails = EpisodeDetails(
        id = id,
        name = name,
        airDate = airDate,
        code = code,
        characters = decodeCharacters(),
        isOfflineSnapshot = true,
        isPartial = false
    )

    private fun EpisodeEntity.decodeCharacters(): List<EpisodeCharacter> =
        runCatching {
            json.decodeFromString<List<CharacterDto>>(characterSnapshotsJson)
                .map { it.toEpisodeCharacter() }
        }.getOrDefault(emptyList())

    private class EpisodePagingSource(
        private val api: RickAndMortyApi,
        private val filters: EpisodeFilters
    ) : PagingSource<Int, Episode>() {
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Episode> {
            val page = params.key ?: 1
            return try {
                val response = api.getEpisodePage(
                    page,
                    filters.name.trim().takeIf(String::isNotBlank),
                    filters.seasonCode
                )
                LoadResult.Page(
                    response.results.map { it.toDomain() },
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (response.info.next == null) null else page + 1
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: HttpException) {
                if (exception.response()?.raw()?.code == 404) LoadResult.Page(emptyList(), null, null)
                else LoadResult.Error(exception)
            } catch (exception: Exception) {
                LoadResult.Error(exception)
            }
        }

        override fun getRefreshKey(state: PagingState<Int, Episode>): Int? =
            state.anchorPosition?.let { anchor ->
                state.closestPageToPosition(anchor)?.let { page ->
                    page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
                }
            }
    }
}

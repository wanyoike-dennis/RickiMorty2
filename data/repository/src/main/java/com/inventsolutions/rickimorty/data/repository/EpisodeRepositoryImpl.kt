package com.inventsolutions.rickimorty.data.repository
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.inventsolutions.rickimorty.data.mapper.toDetails
import com.inventsolutions.rickimorty.data.mapper.toDomain
import com.inventsolutions.rickimorty.data.mapper.toEpisodeCharacter
import com.inventsolutions.rickimorty.data.remote.api.RickAndMortyApi
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.domain.model.Episode
import com.inventsolutions.rickimorty.domain.model.EpisodeDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeFilters
import com.inventsolutions.rickimorty.domain.repository.EpisodeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import retrofit2.HttpException
import javax.inject.Inject
class EpisodeRepositoryImpl @Inject constructor(private val api: RickAndMortyApi, private val json: Json) : EpisodeRepository {
    override fun getEpisodes(filters: EpisodeFilters): Flow<PagingData<Episode>> = Pager(
        config = PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false),
        pagingSourceFactory = { EpisodePagingSource(api, filters) }
    ).flow
    override suspend fun getEpisodeDetails(episodeId: Int): EpisodeDetails {
        val episode = api.getEpisode(episodeId)
        val characterIds = episode.characters.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
        val characters = if (characterIds.isEmpty()) emptyList() else {
            val response = api.getCharactersByIds(characterIds.joinToString(","))
            val dtos = when (response) {
                is JsonArray -> response.map { json.decodeFromJsonElement<CharacterDto>(it) }
                is JsonObject -> listOf(json.decodeFromJsonElement<CharacterDto>(response))
                else -> emptyList()
            }
            val byId = dtos.associateBy { it.id }
            characterIds.mapNotNull { id -> byId[id]?.toEpisodeCharacter() }
        }
        return episode.toDetails(characters)
    }
    private class EpisodePagingSource(private val api: RickAndMortyApi, private val filters: EpisodeFilters) : PagingSource<Int, Episode>() {
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Episode> {
            val page = params.key ?: 1
            return try {
                val response = api.getEpisodePage(page, filters.name.trim().takeIf(String::isNotBlank), filters.seasonCode)
                LoadResult.Page(response.results.map { it.toDomain() },
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (response.info.next == null) null else page + 1)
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
                state.closestPageToPosition(anchor)?.let { page -> page.prevKey?.plus(1) ?: page.nextKey?.minus(1) }
            }
    }
}

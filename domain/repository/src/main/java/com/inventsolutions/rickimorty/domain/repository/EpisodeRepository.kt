package com.inventsolutions.rickimorty.domain.repository
import androidx.paging.PagingData
import com.inventsolutions.rickimorty.domain.model.Episode
import com.inventsolutions.rickimorty.domain.model.EpisodeDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeFilters
import kotlinx.coroutines.flow.Flow
interface EpisodeRepository {
    fun getEpisodes(filters: EpisodeFilters): Flow<PagingData<Episode>>
    suspend fun getEpisodeDetails(episodeId: Int): EpisodeDetails
}

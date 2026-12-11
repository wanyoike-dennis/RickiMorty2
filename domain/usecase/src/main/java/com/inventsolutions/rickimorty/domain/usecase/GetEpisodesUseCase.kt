package com.inventsolutions.rickimorty.domain.usecase
import androidx.paging.PagingData
import com.inventsolutions.rickimorty.domain.model.Episode
import com.inventsolutions.rickimorty.domain.model.EpisodeDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeFilters
import com.inventsolutions.rickimorty.domain.repository.EpisodeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
class GetEpisodesUseCase @Inject constructor(private val repository: EpisodeRepository) {
    operator fun invoke(filters: EpisodeFilters): Flow<PagingData<Episode>> = repository.getEpisodes(filters)
}
class GetEpisodeDetailsUseCase @Inject constructor(private val repository: EpisodeRepository) {
    suspend operator fun invoke(episodeId: Int): EpisodeDetails = repository.getEpisodeDetails(episodeId)
}

package com.inventsolutions.rickimorty.feature.episodes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.inventsolutions.rickimorty.domain.model.EpisodeDetails
import com.inventsolutions.rickimorty.domain.model.EpisodeFilters
import com.inventsolutions.rickimorty.domain.model.RecentlyViewed
import com.inventsolutions.rickimorty.domain.model.RecentlyViewedType
import com.inventsolutions.rickimorty.domain.usecase.GetEpisodeDetailsUseCase
import com.inventsolutions.rickimorty.domain.usecase.GetEpisodesUseCase
import com.inventsolutions.rickimorty.domain.usecase.RecordRecentlyViewedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface EpisodeDetailsUiState {
    data object Loading : EpisodeDetailsUiState
    data class Success(val episode: EpisodeDetails) : EpisodeDetailsUiState
    data class Error(val message: String) : EpisodeDetailsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EpisodesViewModel @Inject constructor(
    getEpisodes: GetEpisodesUseCase,
    private val getEpisodeDetails: GetEpisodeDetailsUseCase,
    private val recordRecentlyViewed: RecordRecentlyViewedUseCase
) : ViewModel() {
    private val _filters = MutableStateFlow(EpisodeFilters())
    val filters = _filters.asStateFlow()
    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()
    val episodes = _filters.flatMapLatest(getEpisodes::invoke).cachedIn(viewModelScope)
    private var filterJob: Job? = null
    private val _detailsState = MutableStateFlow<EpisodeDetailsUiState>(EpisodeDetailsUiState.Loading)
    val detailsState = _detailsState.asStateFlow()
    private var currentEpisodeId: Int? = null
    private var detailsJob: Job? = null

    fun updateSearch(query: String) { _searchText.value = query; scheduleFilterUpdate() }
    fun updateSeason(seasonCode: String?) { _filters.value = _filters.value.copy(seasonCode = seasonCode) }

    fun clearFilters() {
        filterJob?.cancel()
        _searchText.value = ""
        _filters.value = EpisodeFilters()
    }

    private fun scheduleFilterUpdate() {
        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            delay(350)
            _filters.value = _filters.value.copy(name = _searchText.value)
        }
    }

    fun loadDetails(episodeId: Int) {
        if (currentEpisodeId == episodeId && _detailsState.value is EpisodeDetailsUiState.Success) return
        currentEpisodeId = episodeId
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _detailsState.value = EpisodeDetailsUiState.Loading
            _detailsState.value = try {
                getEpisodeDetails(episodeId).let { episode ->
                    recordRecentlyViewedSafely(
                        RecentlyViewed(
                            id = episode.id,
                            type = RecentlyViewedType.EPISODE,
                            title = episode.name,
                            subtitle = "${episode.code} · ${episode.airDate}",
                            imageUrl = "",
                            viewedAt = System.currentTimeMillis()
                        )
                    )
                    EpisodeDetailsUiState.Success(episode)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                EpisodeDetailsUiState.Error("This episode couldn't be loaded. Check your connection and try again.")
            }
        }
    }

    private suspend fun recordRecentlyViewedSafely(item: RecentlyViewed) {
        try {
            recordRecentlyViewed(item)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // History persistence must never prevent the detail page from opening.
        }
    }

    fun retryDetails() { currentEpisodeId?.let(::loadDetails) }
}

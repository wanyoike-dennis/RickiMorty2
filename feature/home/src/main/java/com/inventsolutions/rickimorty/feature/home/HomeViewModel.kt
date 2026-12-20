package com.inventsolutions.rickimorty.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.rickimorty.domain.model.CatalogStats
import com.inventsolutions.rickimorty.domain.model.DiscoveryItem
import com.inventsolutions.rickimorty.domain.usecase.GetRandomDiscoveryUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveRecentlyViewedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

sealed interface RandomDiscoveryState {
    data object Idle : RandomDiscoveryState
    data object Loading : RandomDiscoveryState
    data class Success(val item: DiscoveryItem) : RandomDiscoveryState
    data class Error(val message: String) : RandomDiscoveryState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeRecentlyViewed: ObserveRecentlyViewedUseCase,
    private val getRandomDiscovery: GetRandomDiscoveryUseCase
) : ViewModel() {
    val recentlyViewed = observeRecentlyViewed(12)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _catalogStats = MutableStateFlow<CatalogStats?>(null)
    val catalogStats = _catalogStats.asStateFlow()

    private val _featuredCharacter = MutableStateFlow<DiscoveryItem?>(null)
    val featuredCharacter = _featuredCharacter.asStateFlow()

    private val _randomDiscoveryState = MutableStateFlow<RandomDiscoveryState>(RandomDiscoveryState.Idle)
    val randomDiscoveryState = _randomDiscoveryState.asStateFlow()

    init {
        loadHomeContent()
    }

    private fun loadHomeContent() {
        viewModelScope.launch {
            try {
                _catalogStats.value = getRandomDiscovery.getCatalogStats()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _catalogStats.value = null
            }
        }
        viewModelScope.launch {
            try {
                _featuredCharacter.value =
                    getRandomDiscovery.getDailyFeaturedCharacter(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _featuredCharacter.value = null
            }
        }
    }

    fun discoverRandom() {
        viewModelScope.launch {
            _randomDiscoveryState.value = RandomDiscoveryState.Loading
            _randomDiscoveryState.value = try {
                RandomDiscoveryState.Success(getRandomDiscovery())
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                RandomDiscoveryState.Error("We couldn't open a random portal. Check your connection and try again.")
            }
        }
    }
}

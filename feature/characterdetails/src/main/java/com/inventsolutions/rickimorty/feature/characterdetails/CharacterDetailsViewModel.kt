package com.inventsolutions.rickimorty.feature.characterdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.model.RecentlyViewed
import com.inventsolutions.rickimorty.domain.model.RecentlyViewedType
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.usecase.GetCharacterDetailsUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveIsSavedUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.RemoveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.RecordRecentlyViewedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CharacterDetailsUiState {
    data object Loading : CharacterDetailsUiState
    data class Success(val character: CharacterDetails, val isOfflineSnapshot: Boolean = false) : CharacterDetailsUiState
    data class Error(val message: String) : CharacterDetailsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CharacterDetailsViewModel @Inject constructor(
    private val getCharacterDetails: GetCharacterDetailsUseCase,
    observeIsSaved: ObserveIsSavedUseCase,
    private val observeSavedItem: ObserveSavedItemUseCase,
    private val saveItem: SaveItemUseCase,
    private val removeSavedItem: RemoveSavedItemUseCase,
    private val recordRecentlyViewed: RecordRecentlyViewedUseCase
) : ViewModel() {
    private var currentCharacterId: Int? = null
    private val characterId = MutableStateFlow<Int?>(null)
    val isSaved = characterId.filterNotNull()
        .flatMapLatest { observeIsSaved(SavedItemType.CHARACTER, it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _uiState = MutableStateFlow<CharacterDetailsUiState>(CharacterDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun load(characterId: Int) {
        this.characterId.value = characterId
        if (currentCharacterId == characterId && _uiState.value is CharacterDetailsUiState.Success) return
        currentCharacterId = characterId
        viewModelScope.launch {
            _uiState.value = CharacterDetailsUiState.Loading
            _uiState.value = try {
                val details = getCharacterDetails(characterId)
                recordRecentlyViewedSafely(details.toRecentlyViewed())
                CharacterDetailsUiState.Success(details, isOfflineSnapshot = details.isOfflineSnapshot)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                val snapshot = observeSavedItem(SavedItemType.CHARACTER, characterId).first()
                if (snapshot != null) {
                    snapshot.toCharacterDetails().also { recordRecentlyViewedSafely(it.toRecentlyViewed()) }
                    .let { CharacterDetailsUiState.Success(it, isOfflineSnapshot = true) }
                } else {
                    CharacterDetailsUiState.Error(
                        "This character couldn't be loaded. Check your connection and try again."
                    )
                }
            }
        }
    }

    fun toggleSaved() {
        val character = (_uiState.value as? CharacterDetailsUiState.Success)?.character ?: return
        viewModelScope.launch {
            if (isSaved.value) {
                removeSavedItem(SavedItemType.CHARACTER, character.id)
            } else {
                saveItem(
                    SavedItem(
                        id = character.id,
                        type = SavedItemType.CHARACTER,
                        title = character.name,
                        imageUrl = character.imageUrl,
                        subtitle = "${character.status} · ${character.species}",
                        description = character.locationName,
                        savedAt = System.currentTimeMillis()
                    )
                )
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

    fun retry() {
        currentCharacterId?.let(::load)
    }
}

private fun CharacterDetails.toRecentlyViewed() = RecentlyViewed(
    id = id,
    type = RecentlyViewedType.CHARACTER,
    title = name,
    subtitle = "$status · $species",
    imageUrl = imageUrl,
    viewedAt = System.currentTimeMillis()
)

private fun SavedItem.toCharacterDetails(): CharacterDetails {
    val identity = subtitle.split("·", limit = 2).map(String::trim)
    return CharacterDetails(
        id = id,
        name = title,
        status = identity.getOrElse(0) { "Unknown" },
        species = identity.getOrElse(1) { "Unknown" },
        type = "",
        gender = "",
        imageUrl = imageUrl,
        originName = "Unavailable offline",
        locationName = description,
        episodeAppearances = emptyList(),
        isOfflineSnapshot = true
    )
}

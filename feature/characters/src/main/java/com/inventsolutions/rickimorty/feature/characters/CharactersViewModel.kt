package com.inventsolutions.rickimorty.feature.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.inventsolutions.rickimorty.domain.model.Character
import com.inventsolutions.rickimorty.domain.model.CharacterFilters
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.usecase.GetCharactersUseCase
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedIdsUseCase
import com.inventsolutions.rickimorty.domain.usecase.RemoveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CharactersViewModel @Inject constructor(
    getCharacters: GetCharactersUseCase,
    observeSavedIds: ObserveSavedIdsUseCase,
    private val saveItem: SaveItemUseCase,
    private val removeSavedItem: RemoveSavedItemUseCase
) : ViewModel() {
    private val _filters = MutableStateFlow(CharacterFilters())
    val filters = _filters.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    val characters = _filters.flatMapLatest(getCharacters::invoke).cachedIn(viewModelScope)
    val savedCharacterIds = observeSavedIds(SavedItemType.CHARACTER)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())
    private var searchJob: Job? = null

    fun updateSearch(query: String) {
        _searchText.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            _filters.value = _filters.value.copy(name = query)
        }
    }

    fun updateStatus(status: String?) {
        _filters.value = _filters.value.copy(status = status)
    }

    fun updateSpecies(species: String?) {
        _filters.value = _filters.value.copy(species = species)
    }

    fun updateGender(gender: String?) {
        _filters.value = _filters.value.copy(gender = gender)
    }

    fun clearFilters() {
        searchJob?.cancel()
        _searchText.value = ""
        _filters.value = CharacterFilters()
    }

    fun toggleSaved(character: Character) {
        viewModelScope.launch {
            if (character.id in savedCharacterIds.value) {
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
}
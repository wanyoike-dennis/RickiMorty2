package com.inventsolutions.rickimorty.feature.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.inventsolutions.rickimorty.domain.model.CharacterFilters
import com.inventsolutions.rickimorty.domain.usecase.GetCharactersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CharactersViewModel @Inject constructor(
    getCharacters: GetCharactersUseCase
) : ViewModel() {
    private val _filters = MutableStateFlow(CharacterFilters())
    val filters = _filters.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    val characters = _filters.flatMapLatest(getCharacters::invoke).cachedIn(viewModelScope)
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
}
package com.inventsolutions.rickimorty.feature.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.usecase.ObserveSavedItemsUseCase
import com.inventsolutions.rickimorty.domain.usecase.RemoveSavedItemUseCase
import com.inventsolutions.rickimorty.domain.usecase.SaveItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    observeSavedItems: ObserveSavedItemsUseCase,
    private val removeSavedItem: RemoveSavedItemUseCase,
    private val saveItem: SaveItemUseCase
) : ViewModel() {
    private val query = MutableStateFlow("")
    val searchText = query.asStateFlow()

    val allSavedItems = observeSavedItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedItems = combine(allSavedItems, query) { items, search ->
        items.filter { item ->
            search.isBlank() || listOf(item.title, item.subtitle, item.description)
                .any { it.contains(search, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun updateSearch(value: String) { query.value = value }

    fun remove(item: SavedItem) {
        viewModelScope.launch { removeSavedItem(item.type, item.id) }
    }

    fun restore(item: SavedItem) {
        viewModelScope.launch { saveItem(item) }
    }
}

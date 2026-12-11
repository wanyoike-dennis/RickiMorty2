package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.model.SavedItemType
import com.inventsolutions.rickimorty.domain.repository.SavedItemsRepository
import javax.inject.Inject

class ObserveSavedItemUseCase @Inject constructor(
    private val repository: SavedItemsRepository
) {
    operator fun invoke(type: SavedItemType, id: Int) = repository.observeSavedItem(type, id)
}
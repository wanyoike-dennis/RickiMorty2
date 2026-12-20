package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.repository.SavedItemsRepository
import javax.inject.Inject

class ObserveSavedItemsUseCase @Inject constructor(
    private val repository: SavedItemsRepository
) {
    operator fun invoke() = repository.observeSavedItems()
}
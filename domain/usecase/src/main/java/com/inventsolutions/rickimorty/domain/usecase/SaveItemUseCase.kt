package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.model.SavedItem
import com.inventsolutions.rickimorty.domain.repository.SavedItemsRepository
import javax.inject.Inject

class SaveItemUseCase @Inject constructor(
    private val repository: SavedItemsRepository
) {
    suspend operator fun invoke(item: SavedItem) = repository.save(item)
}
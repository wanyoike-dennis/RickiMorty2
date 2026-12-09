package com.inventsolutions.rickimorty.domain.usecase

import androidx.paging.PagingData
import com.inventsolutions.rickimorty.domain.model.Character
import com.inventsolutions.rickimorty.domain.model.CharacterFilters
import com.inventsolutions.rickimorty.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository
) {
    operator fun invoke(filters: CharacterFilters): Flow<PagingData<Character>> =
        repository.getCharacters(filters)
}
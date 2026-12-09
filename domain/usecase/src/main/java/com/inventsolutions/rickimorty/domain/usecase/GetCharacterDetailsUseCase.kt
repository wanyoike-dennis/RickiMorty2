package com.inventsolutions.rickimorty.domain.usecase

import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.repository.CharacterRepository
import javax.inject.Inject

class GetCharacterDetailsUseCase @Inject constructor(private val repository: CharacterRepository) {
    suspend operator fun invoke(characterId: Int): CharacterDetails = repository.getCharacterDetails(characterId)
}

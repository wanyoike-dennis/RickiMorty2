package com.inventsolutions.rickimorty.domain.repository

import androidx.paging.PagingData
import com.inventsolutions.rickimorty.domain.model.Character
import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.model.CharacterFilters
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getCharacters(filters: CharacterFilters): Flow<PagingData<Character>>
    suspend fun getCharacterDetails(characterId: Int): CharacterDetails
}
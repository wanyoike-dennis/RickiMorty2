package com.inventsolutions.rickimorty.feature.characterdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.rickimorty.domain.model.CharacterDetails
import com.inventsolutions.rickimorty.domain.usecase.GetCharacterDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CharacterDetailsUiState {
    data object Loading : CharacterDetailsUiState
    data class Success(val character: CharacterDetails) : CharacterDetailsUiState
    data class Error(val message: String) : CharacterDetailsUiState
}

@HiltViewModel
class CharacterDetailsViewModel @Inject constructor(private val getCharacterDetails: GetCharacterDetailsUseCase) : ViewModel() {
    private var currentCharacterId: Int? = null
    private val _uiState = MutableStateFlow<CharacterDetailsUiState>(CharacterDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun load(characterId: Int) {
        if (currentCharacterId == characterId && _uiState.value is CharacterDetailsUiState.Success) return
        currentCharacterId = characterId
        viewModelScope.launch {
            _uiState.value = CharacterDetailsUiState.Loading
            _uiState.value = try { CharacterDetailsUiState.Success(getCharacterDetails(characterId)) }
            catch (exception: Exception) {
                CharacterDetailsUiState.Error(exception.message?.takeIf(String::isNotBlank) ?: "We couldn't load this character. Check your connection and try again.")
            }
        }
    }
    fun retry() { currentCharacterId?.let(::load) }
}

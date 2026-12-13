package com.vijay.rickmorty.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.repository.FavoritesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Success(val characters: List<Character>) : FavoritesUiState
}

/**
 * The simplest possible reactive ViewModel: map a Room Flow into UI state.
 * There's no MutableStateFlow, no init { load() }, no refresh logic. The database pushes changes to us.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(favoritesRepository: FavoritesRepository) : ViewModel() {

    val state: StateFlow<FavoritesUiState> = favoritesRepository.observeFavorites()
        .map { characters ->
            if (characters.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Success(characters)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritesUiState.Loading,
        )
}

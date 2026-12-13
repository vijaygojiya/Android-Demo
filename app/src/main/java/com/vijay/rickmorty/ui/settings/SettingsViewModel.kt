package com.vijay.rickmorty.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vijay.rickmorty.domain.model.ThemeMode
import com.vijay.rickmorty.domain.model.UserPreferences
import com.vijay.rickmorty.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Success(val preferences: UserPreferences) : SettingsUiState
}

sealed interface SettingsAction {
    data class ThemeModeSelected(val themeMode: ThemeMode) : SettingsAction
    data class DynamicColorToggled(val enabled: Boolean) : SettingsAction
}

/**
 * Reads AND writes DataStore. Writing doesn't update the UI directly. It goes like this:
 *   tap -> onAction -> repository writes DataStore -> DataStore Flow emits -> state updates -> UI redraws.
 * The same loop also re-themes the whole app, because MainViewModel observes the same Flow.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(private val userPreferencesRepository: UserPreferencesRepository) :
    ViewModel() {

    val state: StateFlow<SettingsUiState> = userPreferencesRepository.userPreferences
        .map(SettingsUiState::Success)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState.Loading,
        )

    fun onAction(action: SettingsAction) {
        viewModelScope.launch {
            when (action) {
                is SettingsAction.ThemeModeSelected -> userPreferencesRepository.setThemeMode(action.themeMode)
                is SettingsAction.DynamicColorToggled -> userPreferencesRepository.setUseDynamicColor(action.enabled)
            }
        }
    }
}

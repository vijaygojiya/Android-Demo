package com.vijay.rickmorty.domain.repository

import com.vijay.rickmorty.domain.model.ThemeMode
import com.vijay.rickmorty.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    /** Emits the current preferences immediately, then again on every change. */
    val userPreferences: Flow<UserPreferences>

    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setUseDynamicColor(useDynamicColor: Boolean)
}

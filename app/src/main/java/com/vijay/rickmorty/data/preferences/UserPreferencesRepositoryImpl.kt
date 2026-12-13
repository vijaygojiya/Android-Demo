package com.vijay.rickmorty.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vijay.rickmorty.domain.model.ThemeMode
import com.vijay.rickmorty.domain.model.UserPreferences
import com.vijay.rickmorty.domain.repository.UserPreferencesRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * DATASTORE: the modern replacement for SharedPreferences.
 *
 * Why it's better:
 *  - Fully async (coroutines + Flow). SharedPreferences could block the main thread on first read.
 *  - Transactional `edit { }`: writes are atomic. There's no apply()-vs-commit() confusion.
 *  - Errors are surfaced as exceptions in the Flow instead of silently swallowed.
 *
 * Preferences DataStore = typed key-value pairs (this file).
 * Proto DataStore = a typed schema object, for larger or structured settings.
 *
 * Depending on the DataStore<Preferences> INTERFACE (injected by Hilt) means tests can give us one
 * backed by a temp file. See UserPreferencesRepositoryImplTest.
 */
class UserPreferencesRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
    UserPreferencesRepository {

    override val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            // A corrupted or unreadable file shouldn't crash the app. Fall back to defaults.
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            UserPreferences(
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                    ?: ThemeMode.SYSTEM,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            )
        }
        .distinctUntilChanged()

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    override suspend fun setUseDynamicColor(useDynamicColor: Boolean) {
        dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = useDynamicColor }
    }

    // Keys are typed: stringPreferencesKey can only hold a String. Store enums by name.
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
    }
}

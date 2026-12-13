package com.vijay.rickmorty.domain.model

/** The user's settings, as the app sees them. How they're stored (DataStore) is a data-layer detail. */
data class UserPreferences(val themeMode: ThemeMode = ThemeMode.SYSTEM, val useDynamicColor: Boolean = false)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

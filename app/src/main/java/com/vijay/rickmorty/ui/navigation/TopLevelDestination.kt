package com.vijay.rickmorty.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.vijay.rickmorty.R
import com.vijay.rickmorty.ui.characterlist.CharactersKey
import com.vijay.rickmorty.ui.favorites.FavoritesKey
import com.vijay.rickmorty.ui.settings.SettingsKey

/** A bottom-bar tab. The ORDER of this list is the order of the tabs. */
data class TopLevelDestination(
    val key: NavKey,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    @StringRes val labelRes: Int,
)

val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination(CharactersKey, Icons.Filled.People, Icons.Outlined.People, R.string.tab_characters),
    TopLevelDestination(FavoritesKey, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, R.string.tab_favorites),
    TopLevelDestination(SettingsKey, Icons.Filled.Settings, Icons.Outlined.Settings, R.string.tab_settings),
)

package com.vijay.rickmorty.ui.favorites

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.vijay.rickmorty.ui.common.rememberDropUnlessResumed
import kotlinx.serialization.Serializable

@Serializable
data object FavoritesKey : NavKey

fun EntryProviderScope<NavKey>.favoritesEntry(onCharacterClick: (Int) -> Unit) {
    entry<FavoritesKey> {
        FavoritesRoute(onCharacterClick = rememberDropUnlessResumed(onCharacterClick))
    }
}

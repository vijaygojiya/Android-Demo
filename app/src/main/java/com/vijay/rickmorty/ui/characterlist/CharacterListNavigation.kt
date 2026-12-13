package com.vijay.rickmorty.ui.characterlist

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.vijay.rickmorty.ui.common.rememberDropUnlessResumed
import kotlinx.serialization.Serializable

/**
 * A NAVIGATION KEY identifies a destination. It's a plain @Serializable class implementing NavKey.
 * Arguments are constructor properties (see CharacterDetailKey). No route strings, no parsing.
 */
@Serializable
data object CharactersKey : NavKey

/** This feature's contribution to the app's entryProvider: "when CharactersKey is on top, show this". */
fun EntryProviderScope<NavKey>.charactersEntry(onCharacterClick: (Int) -> Unit) {
    entry<CharactersKey> {
        CharacterListRoute(onCharacterClick = rememberDropUnlessResumed(onCharacterClick))
    }
}

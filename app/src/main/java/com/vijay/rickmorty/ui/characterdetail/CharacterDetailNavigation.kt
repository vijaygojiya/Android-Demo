package com.vijay.rickmorty.ui.characterdetail

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation ARGUMENTS are just properties of the key. navigate(CharacterDetailKey(42)) opens #42. */
@Serializable
data class CharacterDetailKey(val characterId: Int) : NavKey

fun EntryProviderScope<NavKey>.characterDetailEntry(onBack: () -> Unit) {
    entry<CharacterDetailKey> { key ->
        // PASSING ARGUMENTS TO A VIEWMODEL in Navigation 3: Hilt ASSISTED INJECTION.
        // Hilt supplies the repositories, and we supply the id through the factory.
        // The ViewModelStore decorator gives each CharacterDetailKey instance its own ViewModel,
        // so opening #1, then #2 on top of it, creates two separate ViewModels.
        val viewModel = hiltViewModel<CharacterDetailViewModel, CharacterDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(key.characterId) },
        )
        CharacterDetailRoute(onBack = onBack, viewModel = viewModel)
    }
}

package com.vijay.rickmorty.ui.characterlist

import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.util.DataError

/*
 * The "contract" of a screen: everything that flows between the UI and its ViewModel.
 *
 *     ┌────────────┐   Action (user did X)   ┌──────────────┐
 *     │     UI     │ ──────────────────────▶ │  ViewModel   │
 *     │ (Compose)  │ ◀────────────────────── │              │
 *     └────────────┘   State (draw this)     └──────────────┘
 *                      Event (do this once)
 *
 * This is UNIDIRECTIONAL DATA FLOW (UDF): state flows down, actions flow up.
 * The UI never changes state directly. It asks the ViewModel, and the ViewModel emits new state.
 */

/**
 * UI STATE: one immutable data class describing the WHOLE screen.
 *
 * Why a data class with flags here, and a sealed interface on the detail screen?
 * This screen can be in several states AT ONCE: showing a list AND loading more AND at the
 * end of the list. Independent flags model that well. The detail screen is strictly one of
 * Loading / Success / Error, which is what a sealed interface is for.
 */
data class CharacterListUiState(
    val characters: List<Character> = emptyList(),
    /** First page loading: full-screen spinner. */
    val isLoading: Boolean = false,
    /** Next page loading: spinner at the bottom of the list. */
    val isLoadingMore: Boolean = false,
    /** First page failed: full-screen error with retry. */
    val error: DataError? = null,
    /** No more pages to load. */
    val endReached: Boolean = false,
)

/** Everything the user can DO on this screen. */
sealed interface CharacterListAction {
    data object Retry : CharacterListAction
    data object LoadMore : CharacterListAction
}

/** One-off things the ViewModel asks the UI to do. */
sealed interface CharacterListEvent {
    data class ShowError(val error: DataError) : CharacterListEvent
    data object ShowOfflineNotice : CharacterListEvent
}

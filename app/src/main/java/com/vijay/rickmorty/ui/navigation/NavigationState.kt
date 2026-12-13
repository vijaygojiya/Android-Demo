package com.vijay.rickmorty.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer

/*
 * NAVIGATION 3, THE BIG IDEA
 *
 * Navigation 2: the NavController OWNED the back stack, and you asked it to change ("navigate", "popBackStack").
 * Navigation 3: YOU own the back stack. It's just a list of keys:
 *
 *     [CharactersKey, CharacterDetailKey(1), CharacterDetailKey(42)]
 *                                                         ▲ top = what's on screen
 *
 * Navigate = add a key. Go back = remove the last key. NavDisplay observes the list and shows the top.
 * Because it's plain state, it follows the same Unidirectional Data Flow as the rest of the app.
 *
 * This file is adapted from Google's official "multiple back stacks" recipe. Each bottom tab keeps its
 * own back stack, so switching tabs and coming back restores where you were.
 */

/**
 * Creates navigation state that survives configuration changes AND process death.
 *
 * - rememberNavBackStack: a back stack saved into the saved-instance-state Bundle. That's why every key
 *   must be @Serializable and implement NavKey.
 * - rememberSerializable: like rememberSaveable, but uses a kotlinx.serialization serializer.
 */
@Composable
fun rememberNavigationState(startRoute: NavKey, topLevelRoutes: Set<NavKey>): NavigationState {
    val topLevelRoute = rememberSerializable(
        startRoute,
        topLevelRoutes,
        serializer = MutableStateSerializer(NavKeySerializer()),
    ) {
        mutableStateOf(startRoute)
    }

    val backStacks = topLevelRoutes.associateWith { key -> rememberNavBackStack(key) }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks,
        )
    }
}

/**
 * Holds navigation state. It never changes ITSELF. [Navigator] changes it in response to events,
 * just like a ViewModel changes UI state in response to actions.
 *
 * @param startRoute the home tab. The user always exits the app from here ("exit through home").
 */
class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
) {
    /** The selected bottom-bar tab. Backed by Compose state, so reading it in UI triggers recomposition. */
    var topLevelRoute: NavKey by topLevelRoute

    /** The keys NavDisplay should render: home's stack, plus the selected tab's stack if it isn't home. */
    val stacksInUse: List<NavKey>
        get() = if (topLevelRoute == startRoute) listOf(startRoute) else listOf(startRoute, topLevelRoute)

    /**
     * Turns keys into NavEntries (key + composable content), wrapped in DECORATORS:
     *  - SaveableStateHolder: each entry keeps its rememberSaveable state (scroll position...) while
     *    it's in the back stack, even when not visible.
     *  - ViewModelStore: each entry gets its OWN ViewModelStore, so hiltViewModel() inside an entry is
     *    scoped to that entry and cleared when the entry is popped. Without it, ViewModels would be
     *    scoped to the Activity and never cleared.
     */
    @Composable
    fun toDecoratedEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
        val decoratedEntries = backStacks.mapValues { (_, stack) ->
            val decorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                rememberViewModelStoreNavEntryDecorator<NavKey>(),
            )
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider,
            )
        }
        return stacksInUse.flatMap { decoratedEntries[it].orEmpty() }
    }
}

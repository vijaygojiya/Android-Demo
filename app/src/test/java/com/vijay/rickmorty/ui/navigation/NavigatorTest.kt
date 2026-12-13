package com.vijay.rickmorty.ui.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.vijay.rickmorty.ui.characterdetail.CharacterDetailKey
import com.vijay.rickmorty.ui.characterlist.CharactersKey
import com.vijay.rickmorty.ui.favorites.FavoritesKey
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * In Navigation 3 the back stack is plain state, so navigation logic is testable on the JVM:
 * build a NavigationState, send events to the Navigator, and assert on the lists.
 */
class NavigatorTest {

    private val state = NavigationState(
        startRoute = CharactersKey,
        topLevelRoute = mutableStateOf(CharactersKey),
        backStacks = mapOf(
            CharactersKey to NavBackStack<NavKey>(CharactersKey),
            FavoritesKey to NavBackStack<NavKey>(FavoritesKey),
        ),
    )
    private val navigator = Navigator(state)

    @Test
    fun `navigating to a detail pushes it on the current tab's stack`() {
        navigator.navigate(CharacterDetailKey(1))

        assertEquals(listOf(CharactersKey, CharacterDetailKey(1)), state.backStacks[CharactersKey])
    }

    @Test
    fun `each tab keeps its own back stack`() {
        navigator.navigate(CharacterDetailKey(1))
        navigator.navigate(FavoritesKey)
        navigator.navigate(CharacterDetailKey(2))
        navigator.navigate(CharactersKey)

        assertEquals(CharactersKey, state.topLevelRoute)
        assertEquals(listOf(CharactersKey, CharacterDetailKey(1)), state.backStacks[CharactersKey])
        assertEquals(listOf(FavoritesKey, CharacterDetailKey(2)), state.backStacks[FavoritesKey])
    }

    @Test
    fun `back from the root of another tab exits through home`() {
        navigator.navigate(FavoritesKey)

        navigator.goBack()

        assertEquals(CharactersKey, state.topLevelRoute)
    }

    @Test
    fun `reselecting the current tab pops to its root`() {
        navigator.navigate(CharacterDetailKey(1))
        navigator.navigate(CharacterDetailKey(2))

        navigator.navigate(CharactersKey)

        assertEquals(listOf<NavKey>(CharactersKey), state.backStacks[CharactersKey])
    }
}

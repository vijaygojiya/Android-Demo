package com.vijay.rickmorty.ui.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Handles navigation EVENTS by updating [NavigationState]. Screens never touch the back stack directly.
 * They call callbacks (onCharacterClick, onBack) that the app root wires to this class.
 *
 * It's a plain Kotlin class with no Compose or Android code, so it's unit tested in NavigatorTest.
 */
class Navigator(private val state: NavigationState) {

    fun navigate(route: NavKey) {
        val isTopLevel = route in state.backStacks.keys
        when {
            // Tapping the tab you're already on pops back to that tab's root, like most apps do.
            isTopLevel && route == state.topLevelRoute -> state.backStacks.getValue(route).popToRoot()

            isTopLevel -> state.topLevelRoute = route

            else -> state.backStacks.getValue(state.topLevelRoute).add(route)
        }
    }

    fun goBack() {
        val currentStack = state.backStacks.getValue(state.topLevelRoute)
        if (currentStack.last() == state.topLevelRoute) {
            // At the root of a tab: go to the home tab. At home's root, NavDisplay has a single entry,
            // so it doesn't intercept back and the system closes the app.
            state.topLevelRoute = state.startRoute
        } else {
            currentStack.removeLastOrNull()
        }
    }

    private fun MutableList<NavKey>.popToRoot() {
        while (size > 1) removeLastOrNull()
    }
}

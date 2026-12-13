package com.vijay.rickmorty.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.vijay.rickmorty.ui.characterdetail.CharacterDetailKey
import com.vijay.rickmorty.ui.characterdetail.characterDetailEntry
import com.vijay.rickmorty.ui.characterlist.CharactersKey
import com.vijay.rickmorty.ui.characterlist.charactersEntry
import com.vijay.rickmorty.ui.favorites.favoritesEntry
import com.vijay.rickmorty.ui.settings.settingsEntry

/**
 * The app shell: bottom navigation bar plus NavDisplay.
 *
 * entryProvider maps each key TYPE to its screen. Each feature contributes its own entries through an
 * extension function (charactersEntry, favoritesEntry...), so this file only WIRES features together.
 * In a multi-module app, each feature module would expose its entry function the same way.
 */
@Composable
fun AppRoot(modifier: Modifier = Modifier) {
    val navigationState = rememberNavigationState(
        startRoute = CharactersKey,
        topLevelRoutes = remember { TOP_LEVEL_DESTINATIONS.map { it.key }.toSet() },
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }

    val openCharacter: (Int) -> Unit = { id -> navigator.navigate(CharacterDetailKey(id)) }
    val entryProvider = entryProvider {
        charactersEntry(onCharacterClick = openCharacter)
        favoritesEntry(onCharacterClick = openCharacter)
        settingsEntry()
        characterDetailEntry(onBack = navigator::goBack)
    }

    Scaffold(
        modifier = modifier,
        // Zero insets here: each screen's own Scaffold + TopAppBar handles the status bar (edge-to-edge).
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            AppNavigationBar(
                selectedKey = navigationState.topLevelRoute,
                onSelect = navigator::navigate,
            )
        },
    ) { innerPadding ->
        NavDisplay(
            entries = navigationState.toDecoratedEntries(entryProvider),
            onBack = navigator::goBack,
            modifier = Modifier
                .padding(innerPadding)
                // Tells nested Scaffolds the bottom inset is already handled by the NavigationBar,
                // so they don't add the gesture-bar padding a second time.
                .consumeWindowInsets(innerPadding),
        )
    }
}

@Composable
private fun AppNavigationBar(selectedKey: NavKey, onSelect: (NavKey) -> Unit, modifier: Modifier = Modifier) {
    // NavigationBar applies the navigation-bar inset itself (Material 3 handles edge-to-edge).
    NavigationBar(modifier = modifier) {
        TOP_LEVEL_DESTINATIONS.forEach { destination ->
            val selected = destination.key == selectedKey
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(destination.key) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = null, // the label below already describes it
                    )
                },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}

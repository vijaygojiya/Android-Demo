package com.vijay.rickmorty

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vijay.rickmorty.domain.model.ThemeMode
import com.vijay.rickmorty.ui.navigation.AppRoot
import com.vijay.rickmorty.ui.theme.RickMortyTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * SINGLE-ACTIVITY ARCHITECTURE: one Activity hosts every screen. Screens are composables
 * swapped by Navigation 3's NavDisplay, not separate Activities or Fragments.
 *
 * @AndroidEntryPoint lets Hilt inject into this Activity (`by viewModels()` gets a Hilt ViewModel),
 * and lets hiltViewModel() work inside the composables it hosts.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called BEFORE super.onCreate().
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Keep the splash visible until DataStore has loaded the theme. This avoids a white -> dark flash
        // for users who chose dark mode.
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value is MainUiState.Loading }

        // Draw behind status/nav bars. Each Scaffold applies the insets so nothing is hidden.
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val preferences = (uiState as? MainUiState.Success)?.preferences
            val darkTheme = shouldUseDarkTheme(preferences?.themeMode ?: ThemeMode.SYSTEM)

            // When the in-app theme differs from the system theme, status-bar icons must follow the APP:
            // dark icons on a light app, light icons on a dark app. Re-run whenever darkTheme changes.
            SideEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                )
            }

            RickMortyTheme(
                darkTheme = darkTheme,
                dynamicColor = preferences?.useDynamicColor ?: false,
            ) {
                AppRoot()
            }
        }
    }
}

@Composable
private fun shouldUseDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

package com.vijay.rickmorty.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = PortalGreenDark,
    secondary = SpaceBlue,
    tertiary = MortyYellow,
)

private val DarkColors = darkColorScheme(
    primary = PortalGreen,
    secondary = MortyYellow,
    tertiary = PortalGreen,
)

/**
 * App theme. Wrap the whole UI in it once (MainActivity). Inside, read values with
 * MaterialTheme.colorScheme.primary, MaterialTheme.typography.titleLarge, and so on.
 *
 * dynamicColor = Material You: on Android 12+ the palette comes from the user's wallpaper.
 */
@Composable
fun RickMortyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors

        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}

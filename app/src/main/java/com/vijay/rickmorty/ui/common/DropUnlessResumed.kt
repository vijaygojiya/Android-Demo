package com.vijay.rickmorty.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Prevents the classic "double-tap opens the screen twice" bug.
 *
 * During a navigation transition the old entry's lifecycle drops below RESUMED, so a second tap is ignored.
 * androidx.lifecycle.compose.dropUnlessResumed does this for `() -> Unit`. This version forwards an argument.
 */
@Composable
fun <T> rememberDropUnlessResumed(block: (T) -> Unit): (T) -> Unit {
    val lifecycleOwner = LocalLifecycleOwner.current
    return remember(lifecycleOwner, block) {
        { value ->
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) block(value)
        }
    }
}

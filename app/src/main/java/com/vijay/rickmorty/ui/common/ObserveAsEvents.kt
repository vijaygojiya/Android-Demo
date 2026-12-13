package com.vijay.rickmorty.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Collects ONE-OFF events (show a snackbar, navigate, vibrate) from a ViewModel.
 *
 * STATE vs EVENTS, the most common MVVM confusion:
 *  - STATE (StateFlow): "what the screen looks like right now". Always has a value and is
 *    replayed on rotation. Example: the list of characters.
 *  - EVENT (Channel -> Flow): "something happened once". Must NOT replay on rotation,
 *    or the snackbar would show again every time you rotate.
 *
 * Details:
 *  - repeatOnLifecycle(STARTED): stop collecting when the app is in the background.
 *  - Dispatchers.Main.immediate: handle the event in the same frame, so it isn't lost
 *    during a configuration change.
 *  - rememberUpdatedState: always call the LATEST onEvent lambda without restarting collection.
 */
@Composable
fun <T> ObserveAsEvents(flow: Flow<T>, onEvent: (T) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(flow, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                flow.collect { currentOnEvent(it) }
            }
        }
    }
}

package com.vijay.rickmorty.ui.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp

/**
 * Adds [extra] on every side of Scaffold's inner padding. Pass the result to a LazyColumn's contentPadding:
 * list content then starts below the top bar, but still SCROLLS BEHIND it and the system bars,
 * which is what edge-to-edge looks like.
 */
@Composable
fun PaddingValues.plus(extra: Dp): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection) + extra,
        top = calculateTopPadding() + extra,
        end = calculateEndPadding(layoutDirection) + extra,
        bottom = calculateBottomPadding() + extra,
    )
}

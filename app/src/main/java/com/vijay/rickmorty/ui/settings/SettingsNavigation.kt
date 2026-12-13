package com.vijay.rickmorty.ui.settings

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object SettingsKey : NavKey

fun EntryProviderScope<NavKey>.settingsEntry() {
    entry<SettingsKey> { SettingsRoute() }
}

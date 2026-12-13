package com.vijay.rickmorty.domain.repository

import com.vijay.rickmorty.domain.model.Character
import kotlinx.coroutines.flow.Flow

/**
 * Two kinds of functions, and the difference matters:
 *
 *  - `fun observeX(): Flow<T>`: a STREAM. Collect it and you get the current value now and a new one
 *    every time the data changes. The UI stays in sync automatically, with no manual "refresh".
 *  - `suspend fun doX()`: a ONE-SHOT action. Runs once and returns.
 *
 * Flows come from the kotlinx.coroutines library, which is plain Kotlin, so the domain stays platform-free.
 */
interface FavoritesRepository {
    fun observeFavorites(): Flow<List<Character>>
    fun observeIsFavorite(characterId: Int): Flow<Boolean>

    /** @return true if the character is now a favorite, false if it was removed. */
    suspend fun toggleFavorite(characterId: Int): Boolean
}

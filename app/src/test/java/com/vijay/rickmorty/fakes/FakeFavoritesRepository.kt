package com.vijay.rickmorty.fakes

import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** MutableStateFlow makes an in-memory fake behave like Room: every change is pushed to observers. */
class FakeFavoritesRepository : FavoritesRepository {

    private val favoriteIds = MutableStateFlow<List<Int>>(emptyList())

    override fun observeFavorites(): Flow<List<Character>> =
        favoriteIds.map { ids -> ids.map(FakeCharacterRepository::fakeCharacter) }

    override fun observeIsFavorite(characterId: Int): Flow<Boolean> = favoriteIds.map { characterId in it }

    override suspend fun toggleFavorite(characterId: Int): Boolean {
        var isNowFavorite = false
        favoriteIds.update { ids ->
            if (characterId in ids) {
                ids - characterId
            } else {
                isNowFavorite = true
                listOf(characterId) + ids
            }
        }
        return isNowFavorite
    }
}

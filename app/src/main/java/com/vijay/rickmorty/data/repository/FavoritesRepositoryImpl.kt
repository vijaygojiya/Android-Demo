package com.vijay.rickmorty.data.repository

import com.vijay.rickmorty.data.local.dao.FavoriteDao
import com.vijay.rickmorty.data.mapper.toDomain
import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.repository.FavoritesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Local-only repository: favorites live in Room and work fully offline.
 * No dispatcher needed, because Room's suspend and Flow APIs are already main-safe.
 */
class FavoritesRepositoryImpl @Inject constructor(private val favoriteDao: FavoriteDao) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<Character>> =
        favoriteDao.observeFavoriteCharacters().map { entities -> entities.map { it.toDomain() } }

    override fun observeIsFavorite(characterId: Int): Flow<Boolean> = favoriteDao.observeIsFavorite(characterId)

    override suspend fun toggleFavorite(characterId: Int): Boolean =
        favoriteDao.toggle(characterId, nowMillis = System.currentTimeMillis())
}

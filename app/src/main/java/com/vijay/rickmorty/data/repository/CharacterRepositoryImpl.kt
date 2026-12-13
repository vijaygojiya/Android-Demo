package com.vijay.rickmorty.data.repository

import com.vijay.rickmorty.data.local.dao.CharacterDao
import com.vijay.rickmorty.data.mapper.toDomain
import com.vijay.rickmorty.data.mapper.toEntity
import com.vijay.rickmorty.data.remote.RickMortyApi
import com.vijay.rickmorty.data.remote.safeApiCall
import com.vijay.rickmorty.di.IoDispatcher
import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.model.CharacterPage
import com.vijay.rickmorty.domain.repository.CharacterRepository
import com.vijay.rickmorty.domain.util.AppResult
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * REPOSITORY: coordinates two data sources, the network (Retrofit) and the cache (Room).
 *
 * Strategy: NETWORK FIRST, CACHE FALLBACK.
 *   1. Ask the API.
 *   2. Success  -> save to Room, return fresh data.
 *   3. Failure  -> if Room has this page, return it (flagged isFromCache); otherwise return the error.
 *
 * Other common strategies:
 *   - Cache first: show Room instantly, refresh from network in the background.
 *   - Offline-first stream: the UI observes a Room Flow, and the network only WRITES into Room.
 *     FavoritesRepositoryImpl works like this. For big paged lists, look at Paging 3 + RemoteMediator.
 *
 * Why inject the dispatcher instead of writing Dispatchers.IO directly?
 * Tests can pass a test dispatcher. Hard-coded dispatchers can't be swapped.
 */
class CharacterRepositoryImpl @Inject constructor(
    private val api: RickMortyApi,
    private val characterDao: CharacterDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CharacterRepository {

    override suspend fun getCharacters(page: Int): AppResult<CharacterPage> = withContext(ioDispatcher) {
        when (val remote = safeApiCall { api.getCharacters(page) }) {
            is AppResult.Success -> {
                val entities = remote.data.results.map { it.toEntity(page) }
                characterDao.upsertAll(entities)
                AppResult.Success(
                    CharacterPage(
                        characters = entities.map { it.toDomain() },
                        hasNextPage = remote.data.info.next != null,
                    ),
                )
            }

            is AppResult.Failure -> {
                val cached = characterDao.getCharactersOnPage(page)
                if (cached.isEmpty()) {
                    remote
                } else {
                    val lastCachedPage = characterDao.getLastCachedPage() ?: page
                    AppResult.Success(
                        CharacterPage(
                            characters = cached.map { it.toDomain() },
                            hasNextPage = page < lastCachedPage,
                            isFromCache = true,
                        ),
                    )
                }
            }
        }
    }

    override suspend fun getCharacter(id: Int): AppResult<Character> = withContext(ioDispatcher) {
        val cached = characterDao.getById(id)
        when (val remote = safeApiCall { api.getCharacter(id) }) {
            is AppResult.Success -> {
                // Keep the page we already knew, so the row still shows up in that page's list offline.
                val entity = remote.data.toEntity(page = cached?.page)
                characterDao.upsert(entity)
                AppResult.Success(entity.toDomain())
            }

            is AppResult.Failure -> cached?.let { AppResult.Success(it.toDomain()) } ?: remote
        }
    }
}

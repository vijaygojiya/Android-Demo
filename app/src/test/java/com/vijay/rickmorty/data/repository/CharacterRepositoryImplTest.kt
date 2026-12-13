package com.vijay.rickmorty.data.repository

import com.vijay.rickmorty.domain.util.AppResult
import com.vijay.rickmorty.domain.util.DataError
import com.vijay.rickmorty.fakes.FakeCharacterDao
import com.vijay.rickmorty.fakes.FakeRickMortyApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests the "network first, cache fallback" strategy, with no real network and no real database. */
@OptIn(ExperimentalCoroutinesApi::class)
class CharacterRepositoryImplTest {

    private val api = FakeRickMortyApi()
    private val dao = FakeCharacterDao()
    private val repository = CharacterRepositoryImpl(api, dao, UnconfinedTestDispatcher())

    @Test
    fun `online - returns fresh data and caches it`() = runTest {
        val result = repository.getCharacters(page = 1)

        result as AppResult.Success
        assertFalse(result.data.isFromCache)
        assertEquals(2, dao.getCharactersOnPage(1).size)
    }

    @Test
    fun `offline with cache - returns cached page flagged as cache`() = runTest {
        repository.getCharacters(page = 1)
        repository.getCharacters(page = 2)
        api.isOffline = true

        val result = repository.getCharacters(page = 1)

        result as AppResult.Success
        assertTrue(result.data.isFromCache)
        assertTrue(result.data.hasNextPage) // page 2 is cached too
    }

    @Test
    fun `offline without cache - returns the network error`() = runTest {
        api.isOffline = true

        val result = repository.getCharacters(page = 1)

        assertEquals(AppResult.Failure(DataError.NO_INTERNET), result)
    }

    @Test
    fun `detail fetch keeps the page the character was listed on`() = runTest {
        repository.getCharacters(page = 1) // caches ids 11 and 12 on page 1

        repository.getCharacter(id = 11)

        assertEquals(1, dao.getById(11)?.page)
    }
}

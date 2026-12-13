package com.vijay.rickmorty.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vijay.rickmorty.data.local.dao.CharacterDao
import com.vijay.rickmorty.data.local.dao.FavoriteDao
import com.vijay.rickmorty.data.local.entity.CharacterEntity
import com.vijay.rickmorty.domain.model.CharacterStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * INSTRUMENTED test: runs on a device/emulator against the REAL SQLite engine, which is the only
 * way to check your SQL, JOINs and foreign keys actually work.
 * Run with: ./gradlew :app:connectedDebugAndroidTest
 *
 * inMemoryDatabaseBuilder: the DB lives in RAM and disappears after the test, so every test starts clean.
 */
@RunWith(AndroidJUnit4::class)
class CharacterDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var characterDao: CharacterDao
    private lateinit var favoriteDao: FavoriteDao

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        characterDao = database.characterDao()
        favoriteDao = database.favoriteDao()
    }

    @After
    fun closeDb() = database.close()

    @Test
    fun upsertReplacesRowWithSameId() = runTest {
        characterDao.upsert(entity(id = 1, name = "Old"))
        characterDao.upsert(entity(id = 1, name = "New"))

        assertEquals("New", characterDao.getById(1)?.name)
    }

    @Test
    fun getCharactersOnPageFiltersByPage() = runTest {
        characterDao.upsertAll(listOf(entity(1, page = 1), entity(2, page = 1), entity(3, page = 2)))

        assertEquals(listOf(1, 2), characterDao.getCharactersOnPage(1).map { it.id })
        assertEquals(2, characterDao.getLastCachedPage())
    }

    @Test
    fun toggleFavoriteAddsThenRemoves() = runTest {
        characterDao.upsert(entity(id = 1))

        assertTrue(favoriteDao.toggle(characterId = 1, nowMillis = 0))
        assertEquals(listOf(1), favoriteDao.observeFavoriteCharacters().first().map { it.id })

        assertFalse(favoriteDao.toggle(characterId = 1, nowMillis = 0))
        assertTrue(favoriteDao.observeFavoriteCharacters().first().isEmpty())
    }

    @Test
    fun favoritesAreOrderedNewestFirst() = runTest {
        characterDao.upsertAll(listOf(entity(1), entity(2)))
        favoriteDao.toggle(characterId = 1, nowMillis = 100)
        favoriteDao.toggle(characterId = 2, nowMillis = 200)

        assertEquals(listOf(2, 1), favoriteDao.observeFavoriteCharacters().first().map { it.id })
    }

    private fun entity(id: Int, name: String = "Character $id", page: Int? = 1) = CharacterEntity(
        id = id,
        name = name,
        status = CharacterStatus.ALIVE,
        species = "Human",
        gender = "Male",
        originName = "Earth",
        locationName = "Earth",
        imageUrl = "",
        episodeCount = 1,
        page = page,
    )
}

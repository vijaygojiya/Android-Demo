package com.vijay.rickmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.vijay.rickmorty.data.local.entity.CharacterEntity

/**
 * DAO = Data Access Object. You write the interface plus SQL, and Room generates the implementation
 * at compile time with KSP. The SQL is CHECKED AT COMPILE TIME: a typo in a column name fails the
 * build instead of crashing at runtime.
 *
 * `suspend` DAO functions are MAIN-SAFE. Room runs them on its own background executor,
 * so you can call them from viewModelScope without withContext(Dispatchers.IO).
 */
@Dao
interface CharacterDao {

    /** @Upsert = INSERT, or UPDATE if the primary key already exists. */
    @Upsert
    suspend fun upsertAll(characters: List<CharacterEntity>)

    @Upsert
    suspend fun upsert(character: CharacterEntity)

    @Query("SELECT * FROM characters WHERE page = :page ORDER BY id")
    suspend fun getCharactersOnPage(page: Int): List<CharacterEntity>

    @Query("SELECT * FROM characters WHERE id = :id")
    suspend fun getById(id: Int): CharacterEntity?

    /** The highest page we have cached, or null if the table is empty. */
    @Query("SELECT MAX(page) FROM characters")
    suspend fun getLastCachedPage(): Int?
}

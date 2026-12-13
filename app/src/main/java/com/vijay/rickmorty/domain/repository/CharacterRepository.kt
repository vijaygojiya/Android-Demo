package com.vijay.rickmorty.domain.repository

import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.model.CharacterPage
import com.vijay.rickmorty.domain.util.AppResult

/**
 * THE KEY IDEA OF CLEAN ARCHITECTURE: the Dependency Rule.
 *
 * This interface lives in the DOMAIN layer. Its implementation (CharacterRepositoryImpl)
 * lives in the DATA layer. So:
 *
 *      presentation  ──depends on──▶  domain  ◀──depends on──  data
 *
 * Domain depends on nothing. Data "plugs into" domain by implementing this interface.
 * Hilt connects the two at runtime (see di/RepositoryModule.kt).
 *
 * Notice that callers can't tell whether data comes from Retrofit or Room.
 * We added an offline cache WITHOUT changing this interface or any ViewModel that uses it.
 */
interface CharacterRepository {
    suspend fun getCharacters(page: Int): AppResult<CharacterPage>
    suspend fun getCharacter(id: Int): AppResult<Character>
}

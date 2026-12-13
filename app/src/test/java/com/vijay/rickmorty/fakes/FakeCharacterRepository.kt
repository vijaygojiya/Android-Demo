package com.vijay.rickmorty.fakes

import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.model.CharacterPage
import com.vijay.rickmorty.domain.model.CharacterStatus
import com.vijay.rickmorty.domain.repository.CharacterRepository
import com.vijay.rickmorty.domain.util.AppResult
import com.vijay.rickmorty.domain.util.DataError

/**
 * A FAKE: a real, simple implementation of the interface, for tests.
 * Possible ONLY because ViewModels depend on the CharacterRepository INTERFACE (Clean Architecture).
 * Fakes are usually easier to read and maintain than mocks.
 */
class FakeCharacterRepository : CharacterRepository {

    /** Set this to make the next calls fail. */
    var errorToReturn: DataError? = null
    var totalPages = 3
    var returnFromCache = false
    val requestedPages = mutableListOf<Int>()

    override suspend fun getCharacters(page: Int): AppResult<CharacterPage> {
        requestedPages += page
        errorToReturn?.let { return AppResult.Failure(it) }
        val characters = List(PAGE_SIZE) { index -> fakeCharacter(id = (page - 1) * PAGE_SIZE + index) }
        return AppResult.Success(
            CharacterPage(characters, hasNextPage = page < totalPages, isFromCache = returnFromCache),
        )
    }

    override suspend fun getCharacter(id: Int): AppResult<Character> {
        errorToReturn?.let { return AppResult.Failure(it) }
        return AppResult.Success(fakeCharacter(id))
    }

    companion object {
        const val PAGE_SIZE = 2

        fun fakeCharacter(id: Int) = Character(
            id = id,
            name = "Character %03d".format(id),
            status = CharacterStatus.ALIVE,
            species = "Human",
            gender = "Female",
            originName = "Earth",
            locationName = "Earth",
            imageUrl = "https://example.com/$id.png",
            episodeCount = 1,
        )
    }
}

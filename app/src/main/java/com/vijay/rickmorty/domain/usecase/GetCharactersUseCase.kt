package com.vijay.rickmorty.domain.usecase

import com.vijay.rickmorty.domain.model.CharacterPage
import com.vijay.rickmorty.domain.repository.CharacterRepository
import com.vijay.rickmorty.domain.util.AppResult
import javax.inject.Inject

/**
 * USE CASE: one class = one business action. Name it as a verb: GetX, SaveX, ValidateX.
 *
 * `operator fun invoke` lets callers write `getCharacters(page)` as if the object were a function.
 *
 * WHEN TO WRITE A USE CASE? Google's architecture guide calls the domain layer OPTIONAL.
 * A use case earns its place when it holds logic or is reused, for example:
 *   - combine two repositories (characters + favorites)
 *   - business rules ("hide characters with unknown status for kids mode")
 *   - the same rule needed by several ViewModels
 * This one validates input and sorts each page. Where a use case would only forward a call
 * (favorites, settings, character detail), the ViewModel talks to the repository directly.
 * A pass-through class adds files without adding meaning.
 *
 * `@Inject constructor` tells Hilt how to build this class. javax.inject is a tiny
 * standard annotation (JSR-330), not Android, so the domain stays platform-free.
 */
class GetCharactersUseCase @Inject constructor(private val repository: CharacterRepository) {
    suspend operator fun invoke(page: Int): AppResult<CharacterPage> {
        require(page >= 1) { "Pages start at 1" }
        return when (val result = repository.getCharacters(page)) {
            is AppResult.Success -> AppResult.Success(
                result.data.copy(characters = result.data.characters.sortedBy { it.name }),
            )

            is AppResult.Failure -> result
        }
    }
}

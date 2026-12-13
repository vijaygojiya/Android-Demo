package com.vijay.rickmorty.domain.util

/**
 * A typed result: either [Success] with data or [Failure] with a [DataError].
 *
 * Why not just throw exceptions?
 *  - Exceptions are invisible in a function signature. `suspend fun getCharacter(): Character`
 *    doesn't tell you it can fail. `suspend fun getCharacter(): AppResult<Character>` does,
 *    and the compiler forces every caller to handle both cases in a `when`.
 *  - Retrofit/OkHttp exceptions (HttpException, IOException) are DATA-layer details.
 *    The data layer converts them to [DataError] so the upper layers never see them.
 *
 * `out T` (covariance) means AppResult<Character> can be used where AppResult<Any> is expected,
 * and lets [Failure] be AppResult<Nothing>, which fits ANY AppResult<T>.
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: DataError) : AppResult<Nothing>
}

/** Everything that can go wrong, described in the domain's own words (not HTTP codes). */
enum class DataError {
    NO_INTERNET,
    TIMEOUT,
    NOT_FOUND,
    SERVER,
    SERIALIZATION,
    UNKNOWN,
}

/** Transform the success value and pass a failure through untouched. Handy in repositories. */
inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}

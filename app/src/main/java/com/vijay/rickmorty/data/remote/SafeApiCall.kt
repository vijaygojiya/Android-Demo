package com.vijay.rickmorty.data.remote

import com.vijay.rickmorty.domain.util.AppResult
import com.vijay.rickmorty.domain.util.DataError
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * Runs a network call and turns every possible exception into an [AppResult].
 * This is the "error boundary" between messy I/O and the clean domain.
 *
 * Order matters: catch the most specific exception first.
 * UnknownHostException and SocketTimeoutException are both subclasses of IOException.
 */
suspend fun <T> safeApiCall(call: suspend () -> T): AppResult<T> = try {
    AppResult.Success(call())
} catch (e: CancellationException) {
    // NEVER swallow this. It means the coroutine was cancelled (e.g. the user left
    // the screen and viewModelScope was cleared). Rethrow so cancellation keeps working.
    throw e
} catch (e: UnknownHostException) {
    AppResult.Failure(DataError.NO_INTERNET)
} catch (e: SocketTimeoutException) {
    AppResult.Failure(DataError.TIMEOUT)
} catch (e: IOException) {
    AppResult.Failure(DataError.NO_INTERNET)
} catch (e: HttpException) {
    AppResult.Failure(
        when (e.code()) {
            404 -> DataError.NOT_FOUND
            in 500..599 -> DataError.SERVER
            else -> DataError.UNKNOWN
        },
    )
} catch (e: SerializationException) {
    AppResult.Failure(DataError.SERIALIZATION)
} catch (e: Exception) {
    AppResult.Failure(DataError.UNKNOWN)
}

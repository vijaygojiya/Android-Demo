package com.vijay.rickmorty.data.remote

import com.vijay.rickmorty.data.remote.dto.CharacterDto
import com.vijay.rickmorty.data.remote.dto.CharacterListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * RETROFIT API: you only write an INTERFACE. Retrofit generates the implementation at runtime
 * (see NetworkModule.provideApi -> retrofit.create(...)).
 *
 * - `suspend` functions run the request off the main thread for you and return the parsed body.
 *   Non-2xx responses throw retrofit2.HttpException, network problems throw IOException.
 *   We catch both in safeApiCall().
 * - Paths are RELATIVE (no leading "/"), resolved against BASE_URL "https://rickandmortyapi.com/api/".
 *
 * Try it in a browser: https://rickandmortyapi.com/api/character?page=1
 */
interface RickMortyApi {

    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int): CharacterListResponseDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto

    // If you need the status code or headers, return retrofit2.Response<T> instead:
    // @GET("character/{id}") suspend fun getCharacterRaw(@Path("id") id: Int): Response<CharacterDto>
}

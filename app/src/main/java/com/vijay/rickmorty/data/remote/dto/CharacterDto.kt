package com.vijay.rickmorty.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO = Data Transfer Object. It mirrors the JSON EXACTLY, warts and all.
 *
 * Rules of thumb:
 *  - DTOs never leave the data layer. The mapper turns them into domain models.
 *  - Give fields defaults when the server might omit them, so parsing doesn't crash.
 *  - @SerialName maps a JSON key to a different Kotlin name.
 *  - Unknown JSON keys are ignored because we set `ignoreUnknownKeys = true` in NetworkModule.
 */
@Serializable
data class CharacterListResponseDto(val info: PageInfoDto, val results: List<CharacterDto>)

@Serializable
data class PageInfoDto(
    val count: Int,
    val pages: Int,
    val next: String? = null, // null on the last page
    val prev: String? = null,
)

@Serializable
data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String = "",
    val gender: String,
    val origin: LocationRefDto,
    val location: LocationRefDto,
    @SerialName("image") val imageUrl: String,
    @SerialName("episode") val episodeUrls: List<String> = emptyList(),
)

@Serializable
data class LocationRefDto(val name: String, val url: String = "")

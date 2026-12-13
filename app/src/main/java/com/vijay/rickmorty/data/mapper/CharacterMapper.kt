package com.vijay.rickmorty.data.mapper

import com.vijay.rickmorty.data.local.entity.CharacterEntity
import com.vijay.rickmorty.data.remote.dto.CharacterDto
import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.model.CharacterStatus

/**
 * MAPPERS, written as extension functions so the call site reads naturally: `dto.toEntity(page)`.
 *
 * Data flows in ONE direction:  network DTO ──▶ DB entity ──▶ domain model.
 * Everything the UI sees has passed through the database, so online and offline data look identical.
 *
 * Pure functions, so they're trivial to unit test (CharacterMapperTest).
 */
fun CharacterDto.toEntity(page: Int?): CharacterEntity = CharacterEntity(
    id = id,
    name = name,
    status = status.toCharacterStatus(),
    species = if (type.isBlank()) species else "$species ($type)",
    gender = gender,
    originName = origin.name,
    locationName = location.name,
    imageUrl = imageUrl,
    episodeCount = episodeUrls.size,
    page = page,
)

fun CharacterEntity.toDomain(): Character = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    gender = gender,
    originName = originName,
    locationName = locationName,
    imageUrl = imageUrl,
    episodeCount = episodeCount,
)

private fun String.toCharacterStatus(): CharacterStatus = when (lowercase()) {
    "alive" -> CharacterStatus.ALIVE
    "dead" -> CharacterStatus.DEAD
    else -> CharacterStatus.UNKNOWN
}

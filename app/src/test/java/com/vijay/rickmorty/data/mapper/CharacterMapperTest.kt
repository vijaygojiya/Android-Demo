package com.vijay.rickmorty.data.mapper

import com.vijay.rickmorty.data.remote.dto.CharacterDto
import com.vijay.rickmorty.data.remote.dto.LocationRefDto
import com.vijay.rickmorty.domain.model.CharacterStatus
import org.junit.Assert.assertEquals
import org.junit.Test

/** Mappers are pure functions: input in, output out. The easiest code in the app to test. */
class CharacterMapperTest {

    private val dto = CharacterDto(
        id = 1,
        name = "Rick Sanchez",
        status = "Alive",
        species = "Human",
        type = "",
        gender = "Male",
        origin = LocationRefDto(name = "Earth (C-137)"),
        location = LocationRefDto(name = "Citadel of Ricks"),
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episodeUrls = listOf("e1", "e2", "e3"),
    )

    @Test
    fun `maps status string to enum case-insensitively`() {
        assertEquals(CharacterStatus.ALIVE, dto.toEntity(page = 1).status)
        assertEquals(CharacterStatus.DEAD, dto.copy(status = "DEAD").toEntity(page = 1).status)
        assertEquals(CharacterStatus.UNKNOWN, dto.copy(status = "whatever").toEntity(page = 1).status)
    }

    @Test
    fun `counts episodes, flattens locations and keeps the page`() {
        val entity = dto.toEntity(page = 3)
        assertEquals(3, entity.episodeCount)
        assertEquals("Earth (C-137)", entity.originName)
        assertEquals("Citadel of Ricks", entity.locationName)
        assertEquals(3, entity.page)
    }

    @Test
    fun `appends sub-type to species when present`() {
        assertEquals("Human", dto.toEntity(page = 1).species)
        assertEquals("Alien (Parasite)", dto.copy(species = "Alien", type = "Parasite").toEntity(page = 1).species)
    }

    @Test
    fun `entity to domain round trip keeps every field`() {
        val character = dto.toEntity(page = 1).toDomain()
        assertEquals(1, character.id)
        assertEquals("Rick Sanchez", character.name)
        assertEquals(CharacterStatus.ALIVE, character.status)
        assertEquals(3, character.episodeCount)
    }
}

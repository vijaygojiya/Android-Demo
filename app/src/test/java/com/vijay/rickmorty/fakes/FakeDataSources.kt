package com.vijay.rickmorty.fakes

import com.vijay.rickmorty.data.local.dao.CharacterDao
import com.vijay.rickmorty.data.local.entity.CharacterEntity
import com.vijay.rickmorty.data.remote.RickMortyApi
import com.vijay.rickmorty.data.remote.dto.CharacterDto
import com.vijay.rickmorty.data.remote.dto.CharacterListResponseDto
import com.vijay.rickmorty.data.remote.dto.LocationRefDto
import com.vijay.rickmorty.data.remote.dto.PageInfoDto
import java.io.IOException

/**
 * Data-layer fakes. RickMortyApi and CharacterDao are INTERFACES (Retrofit and Room generate the real
 * ones), so the repository can be tested without a network or a database.
 * Room's real SQL is tested separately, on a device, in androidTest/CharacterDaoTest.
 */
class FakeRickMortyApi : RickMortyApi {

    var isOffline = false
    var totalPages = 2

    override suspend fun getCharacters(page: Int): CharacterListResponseDto {
        if (isOffline) throw IOException("offline")
        return CharacterListResponseDto(
            info = PageInfoDto(
                count = totalPages * 2,
                pages = totalPages,
                next = if (page < totalPages) "next" else null,
            ),
            results = listOf(dto(page * 10 + 1), dto(page * 10 + 2)),
        )
    }

    override suspend fun getCharacter(id: Int): CharacterDto {
        if (isOffline) throw IOException("offline")
        return dto(id)
    }

    private fun dto(id: Int) = CharacterDto(
        id = id,
        name = "Character $id",
        status = "Alive",
        species = "Human",
        gender = "Male",
        origin = LocationRefDto("Earth"),
        location = LocationRefDto("Earth"),
        imageUrl = "https://example.com/$id.png",
    )
}

class FakeCharacterDao : CharacterDao {

    val rows = mutableMapOf<Int, CharacterEntity>()

    override suspend fun upsertAll(characters: List<CharacterEntity>) {
        characters.forEach { rows[it.id] = it }
    }

    override suspend fun upsert(character: CharacterEntity) {
        rows[character.id] = character
    }

    override suspend fun getCharactersOnPage(page: Int): List<CharacterEntity> =
        rows.values.filter { it.page == page }.sortedBy { it.id }

    override suspend fun getById(id: Int): CharacterEntity? = rows[id]

    override suspend fun getLastCachedPage(): Int? = rows.values.mapNotNull { it.page }.maxOrNull()
}

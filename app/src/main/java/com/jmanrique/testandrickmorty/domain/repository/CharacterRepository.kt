package com.jmanrique.testandrickmorty.domain.repository

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters

interface CharacterRepository {
    suspend fun getCharacters(
        page: Int,
        filters: CharacterFilters
    ): Result<List<Character>>

    suspend fun getCharacterById(id: Int): Result<Character>
}

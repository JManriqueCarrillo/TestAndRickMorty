package com.jmanrique.testandrickmorty.domain.repository

import com.jmanrique.testandrickmorty.domain.model.Character

interface CharacterRepository {
    suspend fun getCharacters(page: Int): Result<List<Character>>
    suspend fun getCharacterById(id: Int): Result<Character>
}

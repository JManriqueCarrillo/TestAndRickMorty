package com.jmanrique.testandrickmorty.data.repository

import com.jmanrique.testandrickmorty.data.mapper.toDomain
import com.jmanrique.testandrickmorty.data.remote.RickMortyApi
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val api: RickMortyApi
) : CharacterRepository {

    override suspend fun getCharacters(page: Int): Result<List<Character>> {
        return try {
            val response = api.getCharacters(page)
            Result.success(response.results.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterById(id: Int): Result<Character> {
        return try {
            val response = api.getCharacterById(id)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

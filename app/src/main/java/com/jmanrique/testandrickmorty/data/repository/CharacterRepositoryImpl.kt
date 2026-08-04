package com.jmanrique.testandrickmorty.data.repository

import com.jmanrique.testandrickmorty.data.mapper.toDomain
import com.jmanrique.testandrickmorty.data.remote.RickMortyApi
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val api: RickMortyApi
) : BaseRepository(), CharacterRepository {

    override suspend fun getCharacters(
        page: Int,
        filters: CharacterFilters
    ): Result<List<Character>> {
        return safeApiCall {
            val response = api.getCharacters(
                page = page,
                name = filters.name.ifBlank { null },
                status = filters.status,
                gender = filters.gender
            )
            response.results.map { it.toDomain() }
        }
    }

    override suspend fun getCharacterById(id: Int): Result<Character> {
        return safeApiCall {
            api.getCharacterById(id).toDomain()
        }
    }
}

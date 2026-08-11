package com.jmanrique.testandrickmorty.domain.repository

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.domain.model.Episode
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    suspend fun getCharacters(
        page: Int,
        filters: CharacterFilters
    ): Either<Failure, List<Character>>

    suspend fun getCharacterById(id: Int): Either<Failure, Character>

    suspend fun getEpisodesByIds(ids: String): Either<Failure, List<Episode>>

    fun observeCharacters(filters: CharacterFilters): Flow<List<Character>>

    suspend fun toggleFavorite(character: Character)

    fun getFavoriteIds(): Flow<List<Int>>

    fun getFavoriteCharacters(): Flow<List<Character>>
}

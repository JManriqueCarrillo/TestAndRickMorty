package com.jmanrique.testandrickmorty.domain.repository

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure

interface CharacterRepository {
    suspend fun getCharacters(
        page: Int,
        filters: CharacterFilters
    ): Either<Failure, List<Character>>

}

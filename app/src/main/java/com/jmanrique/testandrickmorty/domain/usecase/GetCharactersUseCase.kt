package com.jmanrique.testandrickmorty.domain.usecase

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import javax.inject.Inject

class GetCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(
        page: Int = 1,
        filters: CharacterFilters = CharacterFilters()
    ): Result<List<Character>> {
        return repository.getCharacters(
            page = page,
            filters = filters
        )
    }
}

package com.jmanrique.testandrickmorty.domain.usecase

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import javax.inject.Inject
import com.jmanrique.testandrickmorty.core.architecture.BaseUseCaseWithParams
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher

class GetCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseUseCaseWithParams<GetCharactersUseCase.Params, List<Character>>(dispatcher) {

    data class Params(val page: Int = 1, val filters: CharacterFilters = CharacterFilters())

    override suspend fun execute(params: Params): Either<Failure, List<Character>> {
        return repository.getCharacters(params.page, params.filters)
    }
}

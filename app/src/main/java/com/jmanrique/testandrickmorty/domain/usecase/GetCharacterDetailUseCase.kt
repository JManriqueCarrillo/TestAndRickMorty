package com.jmanrique.testandrickmorty.domain.usecase

import com.jmanrique.testandrickmorty.core.architecture.BaseUseCaseWithParams
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.di.IoDispatcher
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class GetCharacterDetailUseCase @Inject constructor(
    private val repository: CharacterRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseUseCaseWithParams<Int, Character>(dispatcher) {

    override suspend fun execute(params: Int): Either<Failure, Character> {
        return repository.getCharacterById(params)
    }
}

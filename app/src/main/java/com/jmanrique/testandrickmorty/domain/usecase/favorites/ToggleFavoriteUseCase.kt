package com.jmanrique.testandrickmorty.domain.usecase.favorites

import com.jmanrique.testandrickmorty.core.architecture.BaseUseCaseWithParams
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.di.IoDispatcher
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: CharacterRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseUseCaseWithParams<Character, Unit>(dispatcher) {
    override suspend fun execute(params: Character): Either<Failure, Unit> {
        return try {
            repository.toggleFavorite(params)
            Either.Right(Unit)
        } catch (e: Exception) {
            Either.Left(Failure.fromThrowable(e))
        }
    }
}

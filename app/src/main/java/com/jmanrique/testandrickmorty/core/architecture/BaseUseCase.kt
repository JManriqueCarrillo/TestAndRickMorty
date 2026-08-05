package com.jmanrique.testandrickmorty.core.architecture

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

abstract class BaseUseCase<out Type>(
    protected val coroutineDispatcher: CoroutineDispatcher
) {
    abstract suspend fun execute(): Either<Failure, Type>

    suspend operator fun invoke(): Either<Failure, Type> = withContext(coroutineDispatcher) {
        execute()
    }
}
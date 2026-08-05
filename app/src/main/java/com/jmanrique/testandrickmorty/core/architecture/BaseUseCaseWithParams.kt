package com.jmanrique.testandrickmorty.core.architecture

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

abstract class BaseUseCaseWithParams<in Params, out Type>(
    protected val coroutineDispatcher: CoroutineDispatcher
) {
    abstract suspend fun execute(params: Params): Either<Failure, Type>

    suspend operator fun invoke(params: Params): Either<Failure, Type> = withContext(coroutineDispatcher) {
        execute(params)
    }
}

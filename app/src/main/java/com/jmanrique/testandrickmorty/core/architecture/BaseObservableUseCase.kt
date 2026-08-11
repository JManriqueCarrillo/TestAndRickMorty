package com.jmanrique.testandrickmorty.core.architecture

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

/**
 * Base class for Use Cases that return a continuous stream of data (Flow).
 * Unlike [BaseUseCase], this does not wrap the result in [Either] because
 * reactive streams handle their own lifecycle and errors.
 */
abstract class BaseObservableUseCase<out Type>(
    protected val coroutineDispatcher: CoroutineDispatcher
) {
    abstract fun execute(): Flow<Type>

    operator fun invoke(): Flow<Type> = execute().flowOn(coroutineDispatcher)
}

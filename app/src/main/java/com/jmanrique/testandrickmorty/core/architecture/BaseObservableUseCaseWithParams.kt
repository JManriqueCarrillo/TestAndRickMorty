package com.jmanrique.testandrickmorty.core.architecture

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

/**
 * Base class for Use Cases with parameters that return a continuous stream of data (Flow).
 */
abstract class BaseObservableUseCaseWithParams<in Params, out Type>(
    protected val coroutineDispatcher: CoroutineDispatcher
) {
    abstract fun build(params: Params): Flow<Type>

    operator fun invoke(params: Params): Flow<Type> = build(params).flowOn(coroutineDispatcher)
}

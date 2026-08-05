package com.jmanrique.testandrickmorty.data.repository

import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import retrofit2.HttpException
import java.io.IOException

abstract class BaseRepository {

    protected suspend fun <T> safeApiCall(
        call: suspend () -> T
    ): Either<Failure, T> {
        return try {
            Either.Right(call())
        } catch (e: HttpException) {
            if (e.code() == 404) {
                // Return empty list if 404 for lists, or handle as failure
                // In this project, 404 for characters usually means "no results"
                @Suppress("UNCHECKED_CAST")
                if (emptyList<Any>() is T) {
                    Either.Right(emptyList<Any>() as T)
                } else {
                    Either.Left(Failure.fromThrowable(e))
                }
            } else {
                Either.Left(Failure.fromThrowable(e))
            }
        } catch (e: Exception) {
            Either.Left(Failure.fromThrowable(e))
        }
    }
}

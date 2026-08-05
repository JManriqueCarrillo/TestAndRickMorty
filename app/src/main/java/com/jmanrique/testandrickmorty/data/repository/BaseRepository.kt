package com.jmanrique.testandrickmorty.data.repository

import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import retrofit2.HttpException
import java.io.IOException

@Suppress("UNCHECKED_CAST")
abstract class BaseRepository {
    protected suspend inline fun <reified T> safeApiCall(
        call: suspend () -> T
    ): Either<Failure, T> {
        return try {
            Either.Right(call())
        } catch (e: HttpException) {
            if (e.code() == 404) {
                // Return empty list if 404 for lists, or handle as failure
                // In this project, 404 for characters usually means "no results"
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

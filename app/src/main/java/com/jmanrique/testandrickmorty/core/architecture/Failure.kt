package com.jmanrique.testandrickmorty.core.architecture

import retrofit2.HttpException
import java.io.IOException

sealed class Failure {
    data class NetworkError(val message: String, val throwable: Throwable? = null) : Failure()
    data class ServerError(val message: String, val throwable: Throwable? = null) : Failure()
    data class GenericError(val message: String, val throwable: Throwable? = null) : Failure()
    object None : Failure()

    fun getErrorMessage(): String = when (this) {
        is NetworkError -> message
        is ServerError -> message
        is GenericError -> message
        None -> "Unknown error"
    }

    fun getAssociatedThrowable(): Throwable? = when (this) {
        is NetworkError -> throwable
        is ServerError -> throwable
        is GenericError -> throwable
        None -> null
    }

    companion object {
        fun fromThrowable(t: Throwable): Failure {
            return when (t) {
                is IOException -> NetworkError("Network error: Please check your connection", t)
                is HttpException -> {
                    when (t.code()) {
                        429 -> ServerError("The server is busy. Please wait a moment and try again.", t)
                        else -> ServerError("Server error: ${t.message()}", t)
                    }
                }
                else -> GenericError(t.localizedMessage ?: "An unexpected error occurred", t)
            }
        }
    }
}

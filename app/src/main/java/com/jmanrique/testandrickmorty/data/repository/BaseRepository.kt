package com.jmanrique.testandrickmorty.data.repository

import retrofit2.HttpException
import java.io.IOException

abstract class BaseRepository {

    protected suspend fun <T> safeApiCall(
        call: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(call())
        } catch (e: HttpException) {
            when {
                e.code() == 404 -> {
                    @Suppress("UNCHECKED_CAST")
                    Result.success(emptyList<Any>() as T)
                }
                e.code() == 429 -> {
                    Result.failure(Exception("The server is busy. Please wait a moment and try again.", e))
                }
                else -> {
                    Result.failure(e)
                }
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Please check your connection", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

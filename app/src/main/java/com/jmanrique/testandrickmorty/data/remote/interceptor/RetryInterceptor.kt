package com.jmanrique.testandrickmorty.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class RetryInterceptor(
    private val maxRetries: Int = 3,
    private val initialDelay: Long = 1000
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response = chain.proceed(request)
        var currentDelay = initialDelay
        var attempt = 0

        while (!response.isSuccessful && response.code == 429 && attempt < maxRetries) {
            attempt++
            response.close()
            try {
                Thread.sleep(currentDelay)
            } catch (e: InterruptedException) {
                throw IOException(e)
            }
            currentDelay *= 2
            response = chain.proceed(request)
        }

        return response
    }
}

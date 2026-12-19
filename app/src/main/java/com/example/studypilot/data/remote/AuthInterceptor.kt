package com.example.studypilot.data.remote

import com.example.studypilot.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val original = chain.request()

        val path = original.url.encodedPath

        val isAuthPublicEndpoint =
            path.endsWith("/auth/login") ||
                    path.endsWith("/auth/register")

        val token = sessionManager.getCachedToken()

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        if (!isAuthPublicEndpoint && !token.isNullOrBlank()) {

            requestBuilder.header(
                "Authorization",
                "Bearer $token"
            )
        }

        val response = chain.proceed(
            requestBuilder.build()
        )

        if (
            response.code == 401 &&
            !isAuthPublicEndpoint
        ) {

            response.close()

            sessionManager.clearCachedTokenSync()

            runBlocking {
                sessionManager.clearSession()
            }

            sessionManager.notifySessionExpired()

            return chain.proceed(
                original.newBuilder()
                    .removeHeader("Authorization")
                    .build()
            )
        }

        return response
    }
}

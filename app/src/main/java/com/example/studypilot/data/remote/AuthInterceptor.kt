package com.example.studypilot.data.remote

import com.example.studypilot.data.local.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    private val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {
        val original = chain.request()
        val normalizedPath = original.url.encodedPath.trimEnd('/')

        val isAuthPublicEndpoint =
            normalizedPath.endsWith("/auth/login") ||
                    normalizedPath.endsWith("/auth/register")

        val isLogoutEndpoint =
            normalizedPath.endsWith("/auth/logout")

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        // Fast path dari memori; fallback baca disk hanya sekali jika belum diinisialisasi.
        val token = if (isAuthPublicEndpoint) {
            null
        } else {
            sessionManager.getCachedToken()
                ?: if (!sessionManager.isInitialized()) {
                    runBlocking { sessionManager.getToken() }
                } else {
                    null
                }
        }

        if (!isAuthPublicEndpoint && !token.isNullOrBlank()) {
            requestBuilder.header(
                "Authorization",
                "Bearer $token"
            )
        }

        val response = chain.proceed(requestBuilder.build())

        // Tangani 401 tanpa memblokir thread OkHttp dan hindari hapus sesi baru.
        if (response.code == 401 && !isAuthPublicEndpoint) {
            val currentCached = sessionManager.getCachedToken()
            val shouldInvalidate = when {
                !token.isNullOrBlank() -> token == currentCached
                else -> currentCached.isNullOrBlank()
            }

            if (shouldInvalidate) {
                if (!token.isNullOrBlank()) {
                    sessionManager.clearCachedTokenSync()
                    cleanupScope.launch {
                        sessionManager.clearSessionIfTokenUnchanged()
                    }
                }
                // Logout sudah ditangani alur logout sendiri agar tidak bentrok navigasi.
                if (!isLogoutEndpoint) {
                    sessionManager.notifySessionExpired()
                }
            }
        }

        return response
    }
}
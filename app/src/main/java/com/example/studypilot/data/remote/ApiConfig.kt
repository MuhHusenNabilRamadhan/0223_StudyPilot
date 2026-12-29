package com.example.studypilot.data.remote

import com.example.studypilot.BuildConfig
import com.example.studypilot.util.JsonConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.ConnectionPool
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object ApiConfig {

    val BASE_URL: String = BuildConfig.BASE_URL

    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 45L
    const val WRITE_TIMEOUT_SECONDS = 45L

    private val jsonMediaType = "application/json".toMediaType()

    fun createOkHttpClient(
        interceptors: List<Interceptor> = emptyList()
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            redactHeader("Authorization")
            // BASIC jauh lebih ringan dari BODY dan tetap menampilkan waktu respons (ms).
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .retryOnConnectionFailure(true)
            .apply {
                interceptors.forEach { interceptor ->
                    addInterceptor(interceptor)
                }
            }
            .addInterceptor(loggingInterceptor)
            .build()
    }

    fun createRetrofit(
        client: OkHttpClient = createOkHttpClient()
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(
                JsonConfig.json.asConverterFactory(jsonMediaType)
            )
            .build()
    }

    inline fun <reified T> createService(
        retrofit: Retrofit
    ): T {
        return retrofit.create(T::class.java)
    }
}
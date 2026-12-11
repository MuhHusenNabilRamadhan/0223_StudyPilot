package com.example.studypilot.data.remote

import com.example.percobaanstudy.BuildConfig

object ApiConfig {
    // Terpusat: ubah melalui BuildConfig.BASE_URL di app/build.gradle.kts
    // Default development emulator: http://10.0.2.2:8000/api/v1/
    val BASE_URL: String = BuildConfig.BASE_URL
    const val CONNECT_TIMEOUT_SECONDS = 30L
    const val READ_TIMEOUT_SECONDS = 60L
    const val WRITE_TIMEOUT_SECONDS = 60L
}

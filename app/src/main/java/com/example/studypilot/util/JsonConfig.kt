package com.example.studypilot.util

import kotlinx.serialization.json.Json

object JsonConfig {

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
        coerceInputValues = true
    }
}

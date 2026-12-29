package com.example.studypilot.data.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String? = null,
    val data: T? = null,
    val errors: Map<String, List<String>>? = null
)

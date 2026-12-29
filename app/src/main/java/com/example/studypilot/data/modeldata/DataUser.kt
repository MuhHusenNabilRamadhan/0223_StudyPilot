package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int = 0,
    val nama: String = "",
    @SerialName("program_studi") val programStudi: String = "",
    val email: String = "",
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val nama: String,
    @SerialName("program_studi") val programStudi: String,
    val email: String,
    val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String
)

@Serializable
data class UbahProfilRequest(
    val nama: String,
    @SerialName("program_studi") val programStudi: String,
    val email: String? = null,
    val password: String? = null,
    @SerialName("password_confirmation") val passwordConfirmation: String? = null
)

@Serializable
data class LoginData(
    val token: String = "",
    @SerialName("token_type") val tokenType: String = "Bearer",
    val user: User = User()
)

typealias UserDto = User
typealias AuthDataDto = LoginData
typealias UpdateProfileRequest = UbahProfilRequest
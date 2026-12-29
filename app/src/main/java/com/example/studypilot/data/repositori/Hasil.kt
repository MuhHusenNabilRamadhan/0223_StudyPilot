package com.example.studypilot.data.repositori

sealed interface Hasil<out T> {

    data object Loading : Hasil<Nothing>

    data class Sukses<T>(
        val data: T,
        val message: String? = null
    ) : Hasil<T>

    data class Gagal(
        val message: String,
        val code: Int? = null,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
        val isUnauthorized: Boolean = false,
        val isNetworkError: Boolean = false
    ) : Hasil<Nothing>
}
package com.example.studypilot.domain.model

enum class PeranPesan(val value: String) {
    MAHASISWA("mahasiswa"),
    AI("ai");

    companion object {
        fun fromValue(value: String?): PeranPesan {
            return entries.firstOrNull {
                it.value.equals(value, ignoreCase = true)
            } ?: MAHASISWA
        }
    }
}
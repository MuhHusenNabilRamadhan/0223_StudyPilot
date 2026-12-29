package com.example.studypilot.domain.model

enum class JenisAktivitas(val value: String) {
    PRACTICE("practice"),
    QUIZ("quiz");

    companion object {
        fun fromValue(value: String?): JenisAktivitas {
            return entries.firstOrNull {
                it.value.equals(value, ignoreCase = true)
            } ?: PRACTICE
        }
    }
}
package com.example.studypilot.domain.model

enum class StatusAktivitas(val value: String) {
    BERLANGSUNG("berlangsung"),
    SELESAI("selesai");

    companion object {
        fun fromValue(value: String?): StatusAktivitas {
            return entries.firstOrNull {
                it.value.equals(value, ignoreCase = true)
            } ?: BERLANGSUNG
        }
    }
}
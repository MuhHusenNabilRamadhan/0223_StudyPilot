package com.example.studypilot.domain.model

enum class TingkatKesulitan(val value: String) {
    MUDAH("mudah"),
    SEDANG("sedang"),
    SULIT("sulit");

    companion object {
        fun fromValue(value: String?): TingkatKesulitan {
            return entries.firstOrNull {
                it.value.equals(value, ignoreCase = true)
            } ?: MUDAH
        }
    }
}
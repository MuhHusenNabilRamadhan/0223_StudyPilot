package com.example.studypilot.domain.model

enum class JenisAi(val value: String) {
    RULE_BASED("rule_based"),
    CONTEXTUAL("contextual");

    companion object {
        fun fromValue(value: String?): JenisAi {
            return entries.firstOrNull {
                it.value.equals(value, ignoreCase = true)
            } ?: RULE_BASED
        }
    }
}
package com.example.studypilot.domain.model
enum class StatusPenguasaan(val label: String) {
    BELUM_MENGUASAI("Belum Menguasai"),
    CUKUP_MEMAHAMI("Cukup Memahami"),
    MENGUASAI("Menguasai");

    companion object {
        fun fromScore(score: Int): StatusPenguasaan {
            return when {
                score >= 75 -> MENGUASAI
                score >= 50 -> CUKUP_MEMAHAMI
                else -> BELUM_MENGUASAI
            }
        }

        fun fromLabel(label: String?): StatusPenguasaan {
            return entries.firstOrNull {
                it.label.equals(label, ignoreCase = true)
            } ?: BELUM_MENGUASAI
        }
    }
}
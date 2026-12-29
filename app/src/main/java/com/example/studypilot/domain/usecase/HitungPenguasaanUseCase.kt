package com.example.studypilot.domain.usecase

import com.example.studypilot.domain.model.StatusPenguasaan

object HitungPenguasaanUseCase {

    fun hitung(nilai: Int): StatusPenguasaan {
        return when (nilai.coerceIn(0, 100)) {
            in 0..49 -> StatusPenguasaan.BELUM_MENGUASAI
            in 50..74 -> StatusPenguasaan.CUKUP_MEMAHAMI
            else -> StatusPenguasaan.MENGUASAI
        }
    }
}
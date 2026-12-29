package com.example.studypilot.domain.usecase

import com.example.studypilot.domain.model.StatusPenguasaan

object BuatRekomendasiUseCase {

    fun buatRekomendasi(
        status: StatusPenguasaan
    ): String {
        return when (status) {
            StatusPenguasaan.BELUM_MENGUASAI ->
                "Pelajari kembali materi dan kerjakan latihan tambahan."

            StatusPenguasaan.CUKUP_MEMAHAMI ->
                "Tingkatkan pemahaman dengan mengulang bagian materi yang belum dikuasai."

            StatusPenguasaan.MENGUASAI ->
                "Kamu sudah menguasai materi. Lanjutkan ke materi berikutnya."
        }
    }
}
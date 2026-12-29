package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class JenisAktivitas {
    @SerialName("materi") MATERI,
    @SerialName("practice") PRACTICE,
    @SerialName("quiz") QUIZ,
    @SerialName("ai") AI
}

@Serializable
enum class StatusAktivitas {
    @SerialName("berlangsung") BERLANGSUNG,
    @SerialName("selesai") SELESAI,
    @SerialName("batal") BATAL
}

@Serializable
data class Aktivitas(
    val id: Long = 0L,
    @SerialName("user_id") val userId: Long = 0L,
    @SerialName("materi_id") val materiId: Long? = null,
    @SerialName("topik_id") val topikId: Long? = null,
    @SerialName("jenis_aktivitas") val jenisAktivitas: JenisAktivitas =
        JenisAktivitas.PRACTICE,
    @SerialName("status_aktivitas") val statusAktivitas: StatusAktivitas =
        StatusAktivitas.BERLANGSUNG,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)
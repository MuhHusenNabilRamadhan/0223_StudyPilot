package com.example.studypilot.data.modeldata

import com.example.studypilot.domain.model.TingkatKesulitan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Rekomendasi(
    val id: Int = 0,
    @SerialName("topik_id") val topikId: Int? = null,
    @SerialName("topik_nama") val topikNama: String? = null,
    @SerialName("materi_id") val materiId: Int? = null,
    @SerialName("materi_judul") val materiJudul: String? = null,
    @SerialName("isi_rekomendasi") val isiRekomendasi: String = "",
    @SerialName("tingkat_kesulitan_saran")
    val tingkatKesulitanSaran: TingkatKesulitan? = null,
    @SerialName("tingkat_penguasaan") val tingkatPenguasaan: Double? = null,
    @SerialName("created_at") val createdAt: String? = null
)
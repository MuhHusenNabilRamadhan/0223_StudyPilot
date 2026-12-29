package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Topik(
    val id: Int = 0,
    @SerialName("mata_kuliah_id") val mataKuliahId: Int = 0,
    @SerialName("mata_kuliah_nama") val mataKuliahNama: String? = null,
    @SerialName("nama_topik") val namaTopik: String = "",
    @SerialName("pertemuan_ke") val pertemuanKe: Int? = null,
    val deskripsi: String? = null,
    @SerialName("jumlah_materi") val jumlahMateri: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class TopikRequest(
    @SerialName("nama_topik") val namaTopik: String,
    @SerialName("pertemuan_ke") val pertemuanKe: Int? = null,
    val deskripsi: String? = null
)

typealias TopicDto = Topik
typealias TopicRequest = TopikRequest
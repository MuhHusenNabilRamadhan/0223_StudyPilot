package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MataKuliah(
    val id: Int = 0,
    @SerialName("kode_mk") val kodeMk: String? = null,
    @SerialName("nama_mk") val namaMk: String = "",
    val deskripsi: String? = null,
    @SerialName("jumlah_topik") val jumlahTopik: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class MataKuliahRequest(
    @SerialName("kode_mk") val kodeMk: String? = null,
    @SerialName("nama_mk") val namaMk: String,
    val deskripsi: String? = null
)

typealias CourseDto = MataKuliah
typealias CourseRequest = MataKuliahRequest
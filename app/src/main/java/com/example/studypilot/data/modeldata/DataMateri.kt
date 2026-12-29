package com.example.studypilot.data.modeldata

import com.example.studypilot.domain.model.StatusPemrosesan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Materi(
    val id: Int = 0,
    @SerialName("topik_id") val topikId: Int = 0,
    @SerialName("judul_materi") val judulMateri: String = "",
    val deskripsi: String? = null,
    @SerialName("jenis_file") val jenisFile: String? = null,
    @SerialName("lokasi_file") val lokasiFile: String? = null,
    @SerialName("isi_teks") val isiTeks: String? = null,
    @SerialName("status_pemrosesan") val statusPemrosesan: StatusPemrosesan =
        StatusPemrosesan.MENUNGGU,
    @SerialName("catatan_pemrosesan") val catatanPemrosesan: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

val Materi.title: String
    get() = judulMateri

val Materi.fileName: String?
    get() = lokasiFile

@Serializable
data class MateriRequest(
    @SerialName("topik_id") val topikId: Int,
    @SerialName("judul_materi") val judulMateri: String,
    val deskripsi: String? = null,
    @SerialName("isi_teks") val isiTeks: String? = null
)

@Serializable
data class MaterialFileDto(
    val id: Int = 0,
    @SerialName("jenis_file") val jenisFile: String? = null,
    @SerialName("lokasi_file") val lokasiFile: String? = null,
    val url: String? = null
)

@Serializable
data class MaterialTextCreateRequest(
    @SerialName("topik_id") val topikId: Int,
    @SerialName("judul_materi") val judulMateri: String,
    @SerialName("isi_teks") val isiTeks: String
)

@Serializable
data class MaterialUpdateRequest(
    @SerialName("judul_materi") val title: String
)

@Serializable
data class ProcessingStatusDto(
    val id: Int = 0,
    @SerialName("status_pemrosesan") val statusPemrosesan: StatusPemrosesan = StatusPemrosesan.MENUNGGU,
    @SerialName("catatan_pemrosesan") val catatanPemrosesan: String? = null
)

typealias MaterialDto = Materi
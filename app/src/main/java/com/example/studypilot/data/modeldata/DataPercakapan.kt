package com.example.studypilot.data.modeldata

import com.example.studypilot.domain.model.JenisAi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Percakapan(
    val id: Long = 0L,
    @SerialName("user_id") val userId: Long = 0L,
    @SerialName("materi_id") val materiId: Long? = null,
    @SerialName("jenis_ai") val jenisAi: JenisAi =
        JenisAi.RULE_BASED,
    val judul: String = "Percakapan",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)
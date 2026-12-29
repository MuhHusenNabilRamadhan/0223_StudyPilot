package com.example.studypilot.domain.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable(with = StatusPemrosesanSerializer::class)
enum class StatusPemrosesan(val value: String) {
    MENUNGGU("menunggu"),
    DIPROSES("diproses"),
    SELESAI("selesai"),
    GAGAL("gagal");

    val sedangBerjalan: Boolean
        get() = this == MENUNGGU || this == DIPROSES

    companion object {
        fun fromValue(value: String?): StatusPemrosesan {
            val normalized = value?.trim()?.lowercase()
            return when (normalized) {
                "siap", "selesai" -> SELESAI
                "diproses" -> DIPROSES
                "gagal" -> GAGAL
                else -> MENUNGGU
            }
        }
    }
}

object StatusPemrosesanSerializer : KSerializer<StatusPemrosesan> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("StatusPemrosesan", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: StatusPemrosesan) {
        encoder.encodeString(value.value)
    }

    override fun deserialize(decoder: Decoder): StatusPemrosesan {
        val raw = runCatching { decoder.decodeString() }.getOrNull()
        return StatusPemrosesan.fromValue(raw)
    }
}
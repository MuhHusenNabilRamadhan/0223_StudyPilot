package com.example.studypilot.domain.model

enum class StatusPemrosesan(val value: String) {
    MENUNGGU("menunggu"),
    DIPROSES("diproses"),
    SELESAI("selesai"),
    GAGAL("gagal");

    val sedangBerjalan: Boolean
        get() = this == MENUNGGU || this == DIPROSES

    companion object {
        fun fromValue(value: String?): StatusPemrosesan {
            return entries.firstOrNull {
                it.value.equals(value, ignoreCase = true)
            } ?: MENUNGGU
        }
    }
}
package com.example.studypilot.ui.navigasi.route

import android.net.Uri

object DestinasiRuleBasedAI : DestinasiNavigasi {
    const val ARG_PERCAKAPAN_ID = "percakapanId"
    override val route = "rule_based_ai?$ARG_PERCAKAPAN_ID={$ARG_PERCAKAPAN_ID}"
    override val titleRes = "Asisten AI"

    fun buatRute(percakapanId: Int? = null): String =
        "rule_based_ai?$ARG_PERCAKAPAN_ID=${percakapanId ?: -1}"
}

object DestinasiContextualAI : DestinasiNavigasi {
    const val ARG_MATERI_ID = "materiId"
    const val ARG_JUDUL_MATERI = "judulMateri"
    override val route =
        "contextual_ai/{$ARG_MATERI_ID}?$ARG_JUDUL_MATERI={$ARG_JUDUL_MATERI}"
    override val titleRes = "Contextual AI"

    fun buatRute(materiId: Int, judulMateri: String = ""): String =
        "contextual_ai/$materiId?$ARG_JUDUL_MATERI=${Uri.encode(judulMateri)}"
}
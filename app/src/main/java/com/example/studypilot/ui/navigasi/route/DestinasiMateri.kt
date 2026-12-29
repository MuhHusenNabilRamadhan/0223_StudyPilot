package com.example.studypilot.ui.navigasi.route

object DestinasiMateri : DestinasiNavigasi {
    override val route = "materi"
    override val titleRes = "Materi Kuliah"
}

object DestinasiFormMataKuliah : DestinasiNavigasi {
    const val ARG_MATA_KULIAH_ID = "mataKuliahId"
    override val route = "form_mata_kuliah?$ARG_MATA_KULIAH_ID={$ARG_MATA_KULIAH_ID}"
    override val titleRes = "Form Mata Kuliah"

    fun buatRute(mataKuliahId: Int? = null): String =
        "form_mata_kuliah?$ARG_MATA_KULIAH_ID=${mataKuliahId ?: -1}"
}

object DestinasiFormTopik : DestinasiNavigasi {
    const val ARG_TOPIK_ID = "topikId"
    const val ARG_MATA_KULIAH_ID = "mataKuliahId"
    override val route =
        "form_topik?$ARG_TOPIK_ID={$ARG_TOPIK_ID}&$ARG_MATA_KULIAH_ID={$ARG_MATA_KULIAH_ID}"
    override val titleRes = "Form Topik"

    fun buatRute(topikId: Int? = null, mataKuliahId: Int? = null): String =
        "form_topik?$ARG_TOPIK_ID=${topikId ?: -1}&$ARG_MATA_KULIAH_ID=${mataKuliahId ?: -1}"
}

object DestinasiDetailMateri : DestinasiNavigasi {
    const val ARG_ID = "id"
    override val route = "detail_materi/{$ARG_ID}"
    override val titleRes = "Detail Materi"

    fun buatRute(id: Int): String = "detail_materi/$id"
}

object DestinasiEntryMateri : DestinasiNavigasi {
    const val ARG_TOPIK_ID = "topikId"
    override val route = "entry_materi?$ARG_TOPIK_ID={$ARG_TOPIK_ID}"
    override val titleRes = "Tambah Materi"

    fun buatRute(topikId: Int? = null): String =
        "entry_materi?$ARG_TOPIK_ID=${topikId ?: -1}"
}

object DestinasiEditMateri : DestinasiNavigasi {
    const val ARG_MATERI_ID = "materiId"
    override val route = "edit_materi/{$ARG_MATERI_ID}"
    override val titleRes = "Edit Materi"

    fun buatRute(materiId: Int): String = "edit_materi/$materiId"
}
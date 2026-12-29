package com.example.studypilot.ui.fitur.materi.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.MaterialTextCreateRequest
import com.example.studypilot.data.modeldata.Materi
import com.example.studypilot.data.modeldata.Topik
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.MataKuliahRepository
import com.example.studypilot.domain.repositori.MateriRepository
import com.example.studypilot.domain.repositori.TopikRepository
import com.example.studypilot.ui.navigasi.route.DestinasiEntryMateri
import com.example.studypilot.util.FileTerpilih
import com.example.studypilot.util.FileUploadHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ModeUnggahMateri(val label: String) {
    DOKUMEN("Dokumen"),
    GAMBAR("Gambar"),
    TEKS("Teks")
}

data class EntryMateriUiState(
    val memuatTopik: Boolean = true,
    val gagalMuat: String? = null,
    val jenisGagalMuat: JenisGagalMateri = JenisGagalMateri.LAINNYA,
    val topikTerkunci: Boolean = false,
    val daftarTopik: List<Topik> = emptyList(),
    val topikId: Int? = null,
    val judul: String = "",
    val mode: ModeUnggahMateri = ModeUnggahMateri.DOKUMEN,
    val dokumen: FileTerpilih? = null,
    val gambar: List<FileTerpilih> = emptyList(),
    val teks: String = "",
    val galat: Map<String, String> = emptyMap(),
    val pesanGalat: String? = null,
    val mengunggah: Boolean = false,
    val selesai: Boolean = false,
    val jumlahDibuat: Int = 0
) {
    val topikTerpilih: Topik?
        get() = daftarTopik.firstOrNull { it.id == topikId }
}

private val KUNCI_GALAT_MATERI =
    setOf("topik", "judul_materi", "file", "gambar", "teks")

private fun Map<String, List<String>>.keGalatFieldMateri(): Map<String, String> {
    val hasil = LinkedHashMap<String, String>()

    for ((kunci, daftar) in this) {
        val pesan = daftar.firstOrNull().orEmpty()
        if (pesan.isEmpty()) continue

        val nama = when {
            kunci.startsWith("gambar") || kunci.startsWith("files") -> "gambar"
            kunci == "title" -> "judul_materi"
            kunci == "isi_teks" -> "teks"
            else -> kunci
        }

        if (nama !in hasil) {
            hasil[nama] = pesan
        }
    }

    return hasil
}

class EntryMateriViewModel(
    savedStateHandle: SavedStateHandle,
    private val appContext: Context,
    private val repositoryMataKuliah: MataKuliahRepository,
    private val repositoryTopik: TopikRepository,
    private val repositoryMateri: MateriRepository
) : ViewModel() {

    private val topikAwal: Int? =
        savedStateHandle.get<Int>(DestinasiEntryMateri.ARG_TOPIK_ID)
            ?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        EntryMateriUiState(
            topikTerkunci = topikAwal != null,
            topikId = topikAwal
        )
    )

    val uiState: StateFlow<EntryMateriUiState> =
        _uiState.asStateFlow()

    init {
        muatTopik()
    }

    fun muatTopik() {
        _uiState.update {
            it.copy(memuatTopik = true, gagalMuat = null)
        }

        viewModelScope.launch {
            when (val hasilMk = repositoryMataKuliah.getCourses()) {
                is Hasil.Sukses -> {
                    val semuaTopik = mutableListOf<Topik>()

                    for (mk in hasilMk.data) {
                        val hasilTopik = repositoryTopik.getTopics(mk.id)
                        if (hasilTopik is Hasil.Sukses) {
                            semuaTopik.addAll(
                                hasilTopik.data.map { topik ->
                                    topik.copy(
                                        mataKuliahNama = topik.mataKuliahNama ?: mk.namaMk
                                    )
                                }
                            )
                        }
                    }

                    val daftar = semuaTopik.sortedWith(
                        compareBy<Topik>(
                            { it.mataKuliahNama.orEmpty() },
                            { it.pertemuanKe ?: Int.MAX_VALUE },
                            { it.id }
                        )
                    )

                    if (topikAwal != null && daftar.none { it.id == topikAwal }) {
                        _uiState.update {
                            it.copy(
                                memuatTopik = false,
                                gagalMuat = "Pertemuan/topik tidak ditemukan atau tidak dapat diakses.",
                                jenisGagalMuat = JenisGagalMateri.LAINNYA
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                memuatTopik = false,
                                daftarTopik = daftar,
                                topikId = it.topikId ?: topikAwal
                            )
                        }
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            memuatTopik = false,
                            gagalMuat = hasilMk.message,
                            jenisGagalMuat = if (hasilMk.isNetworkError) {
                                JenisGagalMateri.JARINGAN
                            } else {
                                JenisGagalMateri.LAINNYA
                            }
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun pilihTopik(id: Int) {
        _uiState.update {
            it.copy(
                topikId = id,
                galat = it.galat - "topik",
                pesanGalat = null
            )
        }
    }

    fun ubahJudul(nilai: String) {
        _uiState.update {
            it.copy(
                judul = nilai,
                galat = it.galat - "judul_materi",
                pesanGalat = null
            )
        }
    }

    fun ubahMode(mode: ModeUnggahMateri) {
        _uiState.update {
            it.copy(
                mode = mode,
                galat = it.galat - "file" - "gambar" - "teks",
                pesanGalat = null
            )
        }
    }

    fun pilihDokumen(berkas: FileTerpilih) {
        val galat = FileUploadHelper.validasiDokumen(berkas)

        _uiState.update {
            if (galat == null) {
                it.copy(
                    dokumen = berkas,
                    galat = it.galat - "file",
                    pesanGalat = null
                )
            } else {
                it.copy(
                    dokumen = null,
                    galat = it.galat + ("file" to galat),
                    pesanGalat = null
                )
            }
        }
    }

    fun hapusDokumen() {
        _uiState.update {
            it.copy(
                dokumen = null,
                galat = it.galat - "file"
            )
        }
    }

    fun tambahGambar(baru: List<FileTerpilih>) {
        if (baru.isEmpty()) return

        _uiState.update { state ->
            val gabungan = (state.gambar + baru).distinctBy { it.uri }
            val galat = FileUploadHelper.validasiGambar(gabungan)

            state.copy(
                gambar = gabungan,
                galat = if (galat == null) {
                    state.galat - "gambar"
                } else {
                    state.galat + ("gambar" to galat)
                },
                pesanGalat = null
            )
        }
    }

    fun hapusGambar(berkas: FileTerpilih) {
        _uiState.update { state ->
            val sisa = state.gambar.filterNot {
                it.uri == berkas.uri
            }

            val galat = if (sisa.isEmpty()) {
                null
            } else {
                FileUploadHelper.validasiGambar(sisa)
            }

            state.copy(
                gambar = sisa,
                galat = if (galat == null) {
                    state.galat - "gambar"
                } else {
                    state.galat + ("gambar" to galat)
                }
            )
        }
    }

    fun ubahTeks(nilai: String) {
        _uiState.update {
            it.copy(
                teks = nilai,
                galat = it.galat - "teks",
                pesanGalat = null
            )
        }
    }

    fun unggah() {
        val state = _uiState.value

        if (state.mengunggah || state.memuatTopik) return

        val topik = state.topikId
        val judul = state.judul.trim()
        val dokumen = state.dokumen
        val mode = state.mode

        val galat = mutableMapOf<String, String>()

        if (topik == null) {
            galat["topik"] = "Pilih pertemuan/topik tujuan materi."
        }

        if (judul.isEmpty()) {
            galat["judul_materi"] = "Judul materi wajib diisi."
        } else if (judul.length > 150) {
            galat["judul_materi"] = "Judul materi maksimal 150 karakter."
        }

        when (mode) {
            ModeUnggahMateri.DOKUMEN -> {
                if (dokumen == null) {
                    galat["file"] = "Pilih satu dokumen yang akan diunggah."
                } else {
                    FileUploadHelper.validasiDokumen(dokumen)
                        ?.let { galat["file"] = it }
                }
            }

            ModeUnggahMateri.GAMBAR -> {
                FileUploadHelper.validasiGambar(state.gambar)
                    ?.let { galat["gambar"] = it }
            }

            ModeUnggahMateri.TEKS -> {
                if (state.teks.isBlank()) {
                    galat["teks"] = "Isi materi tidak boleh kosong."
                }
            }
        }

        if (galat.isNotEmpty() || topik == null) {
            _uiState.update {
                it.copy(galat = galat, pesanGalat = null)
            }
            return
        }

        val daftarGambar = state.gambar
        val teks = state.teks.trim()

        _uiState.update {
            it.copy(
                mengunggah = true,
                galat = emptyMap(),
                pesanGalat = null
            )
        }

        viewModelScope.launch {
            val hasil: Hasil<Materi> = when (mode) {
                ModeUnggahMateri.DOKUMEN -> {
                    val parts = if (dokumen != null) {
                        FileUploadHelper.urisToMultipartParts(
                            context = appContext,
                            files = listOf(dokumen),
                            partName = "file"
                        )
                    } else {
                        emptyList()
                    }

                    if (parts.isEmpty()) {
                        Hasil.Gagal("Gagal membaca berkas dokumen yang dipilih.")
                    } else {
                        repositoryMateri.createMultipartMaterial(
                            topicId = topik,
                            title = FileUploadHelper.createTextPart(judul),
                            sourceType = FileUploadHelper.createTextPart("document"),
                            files = parts
                        )
                    }
                }

                ModeUnggahMateri.GAMBAR -> {
                    val parts = FileUploadHelper.urisToMultipartParts(
                        context = appContext,
                        files = daftarGambar,
                        partName = "gambar[]"
                    )

                    if (parts.isEmpty()) {
                        Hasil.Gagal("Gagal membaca berkas gambar yang dipilih.")
                    } else {
                        repositoryMateri.createMultipartMaterial(
                            topicId = topik,
                            title = FileUploadHelper.createTextPart(judul),
                            sourceType = FileUploadHelper.createTextPart("image"),
                            files = parts
                        )
                    }
                }

                ModeUnggahMateri.TEKS -> {
                    repositoryMateri.createTextMaterial(
                        MaterialTextCreateRequest(
                            topikId = topik,
                            judulMateri = judul,
                            isiTeks = teks
                        )
                    )
                }
            }

            when (hasil) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            mengunggah = false,
                            selesai = true,
                            jumlahDibuat = 1
                        )
                    }
                }

                is Hasil.Gagal -> {
                    val galatServer = hasil.fieldErrors.keGalatFieldMateri()
                    val adaFieldDikenal = galatServer.keys.any { it in KUNCI_GALAT_MATERI }

                    _uiState.update {
                        it.copy(
                            mengunggah = false,
                            galat = galatServer,
                            pesanGalat = if (adaFieldDikenal) {
                                null
                            } else {
                                hasil.message
                            }
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }
}
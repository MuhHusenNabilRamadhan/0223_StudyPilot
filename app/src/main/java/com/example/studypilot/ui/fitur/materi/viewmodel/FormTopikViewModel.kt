
package com.example.studypilot.ui.fitur.materi.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.MataKuliah
import com.example.studypilot.data.modeldata.TopikRequest
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.MataKuliahRepository
import com.example.studypilot.domain.repositori.TopikRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormTopikUiState(
    val memuat: Boolean = false,
    val memuatMataKuliah: Boolean = true,
    val menyimpan: Boolean = false,
    val id: Int? = null,
    val daftarMataKuliah: List<MataKuliah> = emptyList(),
    val mataKuliahId: Int? = null,
    val namaTopik: String = "",
    val pertemuanKe: String = "",
    val deskripsi: String = "",
    val galat: Map<String, String> = emptyMap(),
    val pesanGalat: String? = null,
    val selesai: Boolean = false
) {
    val mataKuliahTerpilih: MataKuliah?
        get() = daftarMataKuliah.firstOrNull { it.id == mataKuliahId }
}

class FormTopikViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryMataKuliah: MataKuliahRepository,
    private val repositoryTopik: TopikRepository
) : ViewModel() {

    private val topikId: Int? =
        savedStateHandle.get<Int>("topikId")?.takeIf { it > 0 }

    private val mataKuliahAwal: Int? =
        savedStateHandle.get<Int>("mataKuliahId")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        FormTopikUiState(
            memuat = topikId != null,
            id = topikId,
            mataKuliahId = mataKuliahAwal
        )
    )

    val uiState: StateFlow<FormTopikUiState> = _uiState.asStateFlow()

    init {
        muatMataKuliah()
    }

    private fun muatMataKuliah() {
        viewModelScope.launch {
            try {
                when (val hasil = repositoryMataKuliah.getCourses()) {
                    is Hasil.Sukses -> {
                        _uiState.update {
                            it.copy(
                                memuatMataKuliah = false,
                                daftarMataKuliah = hasil.data
                            )
                        }

                        if (topikId != null) {
                            muatDetailTopik()
                        }
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                memuatMataKuliah = false,
                                memuat = false,
                                pesanGalat = hasil.message
                            )
                        }
                    }

                    Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                memuatMataKuliah = false,
                                memuat = false,
                                pesanGalat = "Pemuatan daftar mata kuliah belum berhasil. Silakan coba lagi."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        memuatMataKuliah = false,
                        memuat = false,
                        pesanGalat = e.message
                            ?: "Terjadi kesalahan saat memuat daftar mata kuliah."
                    )
                }
            }
        }
    }

    private suspend fun muatDetailTopik() {
        val id = topikId ?: return

        try {
            when (val hasil = repositoryTopik.getTopicDetail(id)) {
                is Hasil.Sukses -> {
                    val data = hasil.data

                    _uiState.update {
                        it.copy(
                            memuat = false,
                            mataKuliahId = data.mataKuliahId,
                            namaTopik = data.namaTopik,
                            pertemuanKe = data.pertemuanKe?.toString().orEmpty(),
                            deskripsi = data.deskripsi.orEmpty()
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            memuat = false,
                            pesanGalat = hasil.message
                        )
                    }
                }

                Hasil.Loading -> {
                    _uiState.update {
                        it.copy(
                            memuat = false,
                            pesanGalat = "Detail topik belum berhasil dimuat. Silakan coba lagi."
                        )
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    memuat = false,
                    pesanGalat = e.message
                        ?: "Terjadi kesalahan saat memuat detail topik."
                )
            }
        }
    }

    fun pilihMataKuliah(id: Int) {
        _uiState.update {
            it.copy(
                mataKuliahId = id,
                galat = it.galat - "mata_kuliah_id",
                pesanGalat = null
            )
        }
    }

    fun ubahNamaTopik(nilai: String) {
        _uiState.update {
            it.copy(
                namaTopik = nilai,
                galat = it.galat - "nama_topik",
                pesanGalat = null
            )
        }
    }

    fun ubahPertemuanKe(nilai: String) {
        _uiState.update {
            it.copy(
                pertemuanKe = nilai.filter { karakter ->
                    karakter.isDigit()
                },
                galat = it.galat - "pertemuan_ke",
                pesanGalat = null
            )
        }
    }

    fun ubahDeskripsi(nilai: String) {
        _uiState.update {
            it.copy(
                deskripsi = nilai,
                galat = it.galat - "deskripsi",
                pesanGalat = null
            )
        }
    }

    fun simpan() {
        val state = _uiState.value

        if (
            state.menyimpan ||
            state.memuat ||
            state.memuatMataKuliah ||
            state.selesai
        ) return

        val nama = state.namaTopik.trim()
        val pertemuan = state.pertemuanKe.toIntOrNull()
        val deskripsi = state.deskripsi.trim()

        val galat = mutableMapOf<String, String>()

        if (state.mataKuliahId == null) {
            galat["mata_kuliah_id"] =
                "Pilih mata kuliah terlebih dahulu."
        }

        if (nama.isEmpty()) {
            galat["nama_topik"] = "Nama topik wajib diisi."
        } else if (nama.length > 150) {
            galat["nama_topik"] =
                "Nama topik maksimal 150 karakter."
        }

        if (
            state.pertemuanKe.isNotBlank() &&
            (pertemuan == null || pertemuan < 1)
        ) {
            galat["pertemuan_ke"] =
                "Nomor pertemuan harus berupa angka minimal 1."
        }

        if (galat.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    galat = galat,
                    pesanGalat = null
                )
            }
            return
        }

        val courseId = state.mataKuliahId ?: return

        val request = TopikRequest(
            namaTopik = nama,
            pertemuanKe = pertemuan,
            deskripsi = deskripsi.ifBlank { null }
        )

        _uiState.update {
            it.copy(
                menyimpan = true,
                galat = emptyMap(),
                pesanGalat = null
            )
        }

        viewModelScope.launch {
            try {
                val hasil = if (topikId == null) {
                    repositoryTopik.createTopic(courseId, request)
                } else {
                    repositoryTopik.updateTopic(topikId, request)
                }

                when (hasil) {
                    is Hasil.Sukses -> {
                        _uiState.update {
                            it.copy(
                                menyimpan = false,
                                selesai = true,
                                pesanGalat = null
                            )
                        }
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                menyimpan = false,
                                galat = hasil.fieldErrors.mapValues { entry ->
                                    entry.value.firstOrNull().orEmpty()
                                }.filterValues { it.isNotBlank() },
                                pesanGalat = hasil.message
                            )
                        }
                    }

                    Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                menyimpan = false,
                                pesanGalat = "Penyimpanan topik belum berhasil diselesaikan. Silakan coba lagi."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        menyimpan = false,
                        pesanGalat = e.message
                            ?: "Terjadi kesalahan saat menyimpan topik."
                    )
                }
            }
        }
    }

    fun pesanDitampilkan() {
        _uiState.update {
            it.copy(pesanGalat = null)
        }
    }
}

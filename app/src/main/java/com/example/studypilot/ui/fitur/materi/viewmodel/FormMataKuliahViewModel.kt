package com.example.studypilot.ui.fitur.materi.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.MataKuliahRequest
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.MataKuliahRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormMataKuliahUiState(
    val memuat: Boolean = false,
    val menyimpan: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val id: Int? = null,
    val kodeMk: String = "",
    val namaMk: String = "",
    val deskripsi: String = "",
    val galat: Map<String, String> = emptyMap(),
    val pesanGalat: String? = null,
    val selesai: Boolean = false,
    val terhapus: Boolean = false
)

class FormMataKuliahViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MataKuliahRepository
) : ViewModel() {

    private val mataKuliahId: Int? =
        savedStateHandle.get<Int>("mataKuliahId")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        FormMataKuliahUiState(
            memuat = mataKuliahId != null,
            id = mataKuliahId
        )
    )

    val uiState: StateFlow<FormMataKuliahUiState> = _uiState.asStateFlow()

    init {
        if (mataKuliahId != null) {
            muatDetail()
        }
    }

    private fun muatDetail() {
        val id = mataKuliahId ?: return

        viewModelScope.launch {
            try {
                when (val hasil = repository.getCourseDetail(id)) {
                    is Hasil.Sukses -> {
                        val data = hasil.data

                        _uiState.update {
                            it.copy(
                                memuat = false,
                                kodeMk = data.kodeMk.orEmpty(),
                                namaMk = data.namaMk,
                                deskripsi = data.deskripsi.orEmpty(),
                                pesanGalat = null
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
                                pesanGalat = "Data mata kuliah belum berhasil dimuat. Silakan coba lagi."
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
                            ?: "Terjadi kesalahan saat memuat mata kuliah."
                    )
                }
            }
        }
    }

    fun ubahKodeMk(nilai: String) {
        _uiState.update {
            it.copy(
                kodeMk = nilai,
                galat = it.galat - "kode_mk",
                pesanGalat = null
            )
        }
    }

    fun ubahNamaMk(nilai: String) {
        _uiState.update {
            it.copy(
                namaMk = nilai,
                galat = it.galat - "nama_mk",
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

        if (state.menyimpan || state.sedangMenghapus || state.memuat || state.selesai || state.terhapus) return

        val nama = state.namaMk.trim()
        val kode = state.kodeMk.trim()
        val deskripsi = state.deskripsi.trim()

        val galat = mutableMapOf<String, String>()

        if (nama.isEmpty()) {
            galat["nama_mk"] = "Nama mata kuliah wajib diisi."
        } else if (nama.length > 150) {
            galat["nama_mk"] = "Nama mata kuliah maksimal 150 karakter."
        }

        if (kode.length > 30) {
            galat["kode_mk"] = "Kode mata kuliah maksimal 30 karakter."
        }

        if (deskripsi.length > 1000) {
            galat["deskripsi"] = "Deskripsi maksimal 1000 karakter."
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

        val request = MataKuliahRequest(
            kodeMk = kode.ifBlank { null },
            namaMk = nama,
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
                val hasil = if (mataKuliahId == null) {
                    repository.createCourse(request)
                } else {
                    repository.updateCourse(mataKuliahId, request)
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
                                pesanGalat = "Penyimpanan belum berhasil diselesaikan. Silakan coba lagi."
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
                            ?: "Terjadi kesalahan saat menyimpan mata kuliah."
                    )
                }
            }
        }
    }

    fun hapus() {
        val id = mataKuliahId ?: return
        val state = _uiState.value

        if (state.sedangMenghapus || state.menyimpan || state.memuat || state.selesai || state.terhapus) return

        _uiState.update {
            it.copy(
                sedangMenghapus = true,
                pesanGalat = null
            )
        }

        viewModelScope.launch {
            try {
                when (val hasil = repository.deleteCourse(id)) {
                    is Hasil.Sukses -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapus = false,
                                terhapus = true,
                                pesanGalat = null
                            )
                        }
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapus = false,
                                pesanGalat = hasil.message
                            )
                        }
                    }

                    Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapus = false,
                                pesanGalat = "Penghapusan mata kuliah belum berhasil diselesaikan. Silakan coba lagi."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenghapus = false,
                        pesanGalat = e.message
                            ?: "Terjadi kesalahan saat menghapus mata kuliah."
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
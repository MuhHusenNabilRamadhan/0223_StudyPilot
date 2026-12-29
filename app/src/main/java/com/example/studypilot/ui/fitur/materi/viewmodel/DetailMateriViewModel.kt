package com.example.studypilot.ui.fitur.materi.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.Materi
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.MateriRepository
import com.example.studypilot.ui.navigasi.route.DestinasiDetailMateri
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class JenisGagalMateri {
    JARINGAN,
    LAINNYA
}

data class DetailMateriUiState(
    val memuat: Boolean = true,
    val materi: Materi? = null,
    val gagalMuat: String? = null,
    val jenisGagalMuat: JenisGagalMateri = JenisGagalMateri.LAINNYA,
    val memprosesUlang: Boolean = false,
    val menghapus: Boolean = false,
    val pesanInfo: String? = null,
    val terhapus: Boolean = false
)

class DetailMateriViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryMateri: MateriRepository
) : ViewModel() {

    private val materiId: Int =
        savedStateHandle.get<Int>(DestinasiDetailMateri.ARG_ID) ?: -1

    private val _uiState = MutableStateFlow(
        if (materiId < 0) {
            DetailMateriUiState(
                memuat = false,
                gagalMuat = "Materi tidak valid."
            )
        } else {
            DetailMateriUiState()
        }
    )

    val uiState: StateFlow<DetailMateriUiState> = _uiState.asStateFlow()

    private var layarTerlihat = false
    private var muatJob: Job? = null
    private var pollingJob: Job? = null

    fun layarAktif(aktif: Boolean) {
        layarTerlihat = aktif

        if (aktif) {
            muat()
        } else {
            pollingJob?.cancel()
            pollingJob = null
        }
    }

    fun muat(tampilkanMemuat: Boolean = false) {
        if (materiId < 0 || muatJob?.isActive == true) return

        if (tampilkanMemuat) {
            _uiState.update {
                it.copy(memuat = true, gagalMuat = null)
            }
        }

        muatJob = viewModelScope.launch {
            when (val hasil = repositoryMateri.getMaterialDetail(materiId)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            memuat = false,
                            materi = hasil.data,
                            gagalMuat = null
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        if (it.materi != null) {
                            it.copy(memuat = false)
                        } else {
                            it.copy(
                                memuat = false,
                                gagalMuat = hasil.message,
                                jenisGagalMuat = if (hasil.isNetworkError) {
                                    JenisGagalMateri.JARINGAN
                                } else {
                                    JenisGagalMateri.LAINNYA
                                }
                            )
                        }
                    }
                }

                Hasil.Loading -> Unit
            }

            aturPolling()
        }
    }

    private fun aturPolling() {
        val perluPolling = layarTerlihat &&
                (_uiState.value.materi?.statusPemrosesan?.sedangBerjalan == true)

        if (!perluPolling) {
            if (!layarTerlihat) {
                pollingJob?.cancel()
                pollingJob = null
            }
            return
        }

        if (pollingJob?.isActive == true) return

        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(INTERVAL_POLLING_MS)

                val hasil = repositoryMateri.getProcessingStatus(materiId)

                if (hasil is Hasil.Sukses) {
                    val status = hasil.data.statusPemrosesan

                    if (!status.sedangBerjalan) {
                        val detail = repositoryMateri.getMaterialDetail(materiId)

                        if (detail is Hasil.Sukses) {
                            _uiState.update {
                                it.copy(materi = detail.data)
                            }
                        } else {
                            _uiState.update { state ->
                                val materi = state.materi ?: return@update state

                                state.copy(
                                    materi = materi.copy(
                                        statusPemrosesan = status,
                                        catatanPemrosesan = hasil.data.catatanPemrosesan
                                    )
                                )
                            }
                        }

                        break
                    } else {
                        _uiState.update { state ->
                            val materi = state.materi ?: return@update state

                            state.copy(
                                materi = materi.copy(
                                    statusPemrosesan = status,
                                    catatanPemrosesan = hasil.data.catatanPemrosesan
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun prosesUlang() {
        if (materiId < 0 || _uiState.value.memprosesUlang) return

        _uiState.update {
            it.copy(memprosesUlang = true)
        }

        viewModelScope.launch {
            when (val hasil = repositoryMateri.processMaterial(materiId)) {
                is Hasil.Sukses -> {
                    _uiState.update { state ->
                        state.copy(
                            memprosesUlang = false,
                            materi = state.materi?.copy(
                                statusPemrosesan = hasil.data.statusPemrosesan,
                                catatanPemrosesan = hasil.data.catatanPemrosesan
                            ),
                            pesanInfo = "Pemrosesan materi dimulai ulang."
                        )
                    }

                    aturPolling()
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            memprosesUlang = false,
                            pesanInfo = hasil.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun hapus() {
        if (materiId < 0 || _uiState.value.menghapus) return

        _uiState.update {
            it.copy(menghapus = true)
        }

        viewModelScope.launch {
            when (val hasil = repositoryMateri.deleteMaterial(materiId)) {
                is Hasil.Sukses -> {
                    pollingJob?.cancel()

                    _uiState.update {
                        it.copy(
                            menghapus = false,
                            terhapus = true
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            menghapus = false,
                            pesanInfo = hasil.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun pesanDitampilkan() {
        _uiState.update {
            it.copy(pesanInfo = null)
        }
    }

    private companion object {
        const val INTERVAL_POLLING_MS = 3_000L
    }
}
package com.example.studypilot.ui.fitur.materi.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.MaterialUpdateRequest
import com.example.studypilot.data.modeldata.fileName
import com.example.studypilot.data.modeldata.title
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.MateriRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditMateriUiState(
    val materiId: Int = 0,
    val judul: String = "",
    val namaFile: String = "",
    val sedangMemuat: Boolean = false,
    val sedangMenyimpan: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val terhapus: Boolean = false,
    val pesanError: String? = null,
    val pesanSukses: String? = null
)

class EditMateriViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryMateri: MateriRepository
) : ViewModel() {

    private val materiId: Int =
        savedStateHandle["materiId"] ?: 0

    private val _uiState = MutableStateFlow(
        EditMateriUiState(materiId = materiId)
    )
    val uiState: StateFlow<EditMateriUiState> = _uiState.asStateFlow()

    init {
        muatDetail()
    }

    fun muatDetail() {
        if (materiId == 0) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMemuat = true, pesanError = null)
            }

            when (val hasil = repositoryMateri.getMaterialDetail(materiId)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            judul = hasil.data.title,
                            namaFile = hasil.data.fileName.orEmpty(),
                            sedangMemuat = false
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = hasil.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun ubahJudul(judul: String) {
        _uiState.update {
            it.copy(judul = judul, pesanError = null)
        }
    }

    fun simpanPerubahan() {
        val state = _uiState.value

        if (materiId == 0 || state.sedangMenyimpan || state.sedangMenghapus || state.sedangMemuat) {
            return
        }

        if (state.judul.isBlank()) {
            _uiState.update {
                it.copy(pesanError = "Judul materi tidak boleh kosong")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMenyimpan = true, pesanError = null)
            }

            val request = MaterialUpdateRequest(
                title = state.judul.trim()
            )

            when (val hasil = repositoryMateri.updateMaterial(materiId, request)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            sedangMenyimpan = false,
                            pesanSukses = "Materi berhasil diperbarui"
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            sedangMenyimpan = false,
                            pesanError = hasil.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun hapusMateri() {
        val state = _uiState.value

        if (materiId == 0 || state.sedangMenghapus || state.sedangMenyimpan || state.sedangMemuat) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangMenghapus = true, pesanError = null)
            }

            when (val hasil = repositoryMateri.deleteMaterial(materiId)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            sedangMenghapus = false,
                            terhapus = true
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            sedangMenghapus = false,
                            pesanError = hasil.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun hapusPesan() {
        _uiState.update {
            it.copy(pesanError = null, pesanSukses = null, terhapus = false)
        }
    }
}
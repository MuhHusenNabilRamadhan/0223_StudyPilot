package com.example.studypilot.ui.fitur.riwayat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.Riwayat
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.data.repositori.RepositoryDashboard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RiwayatUiState {
    data object Memuat : RiwayatUiState
    data class Berhasil(val data: Riwayat) : RiwayatUiState
    data class Gagal(val pesan: String) : RiwayatUiState
}

class RiwayatViewModel(
    private val repositoryDashboard: RepositoryDashboard
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<RiwayatUiState>(RiwayatUiState.Memuat)

    val uiState: StateFlow<RiwayatUiState> =
        _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.value = RiwayatUiState.Memuat

            when (val hasil = repositoryDashboard.riwayat()) {
                is Hasil.Sukses -> {
                    _uiState.value =
                        RiwayatUiState.Berhasil(hasil.data)
                }

                is Hasil.Gagal -> {
                    _uiState.value =
                        RiwayatUiState.Gagal(hasil.message)
                }

                is Hasil.Loading -> Unit
            }
        }
    }
}


package com.example.studypilot.ui.fitur.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.Dashboard
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.data.repositori.RepositoryDashboard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    data object Memuat : DashboardUiState

    data class Berhasil(
        val data: Dashboard,
        val sedangRefresh: Boolean = false,
        val pesanErrorRefresh: String? = null
    ) : DashboardUiState

    data class Gagal(
        val pesan: String
    ) : DashboardUiState
}

class DashboardViewModel(
    private val repositoryDashboard: RepositoryDashboard
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DashboardUiState>(DashboardUiState.Memuat)

    val uiState: StateFlow<DashboardUiState> =
        _uiState.asStateFlow()

    private var muatJob: Job? = null

    init {
        muat()
    }

    fun muat() {
        // Hindari request bersamaan.
        if (muatJob?.isActive == true) return

        val stateSebelumnya = _uiState.value
        val dataLama = (stateSebelumnya as? DashboardUiState.Berhasil)?.data

        if (dataLama == null) {
            _uiState.value = DashboardUiState.Memuat
        } else {
            _uiState.value = DashboardUiState.Berhasil(
                data = dataLama,
                sedangRefresh = true
            )
        }

        muatJob = viewModelScope.launch {
            try {
                when (val hasil = repositoryDashboard.getDashboard()) {
                    is Hasil.Sukses -> {
                        _uiState.value = DashboardUiState.Berhasil(
                            data = hasil.data
                        )
                    }

                    is Hasil.Gagal -> {
                        if (dataLama != null) {
                            _uiState.value = DashboardUiState.Berhasil(
                                data = dataLama,
                                pesanErrorRefresh = hasil.message
                            )
                        } else {
                            _uiState.value = DashboardUiState.Gagal(
                                pesan = hasil.message
                            )
                        }
                    }

                    is Hasil.Loading -> {
                        if (dataLama != null) {
                            _uiState.value = DashboardUiState.Berhasil(
                                data = dataLama,
                                pesanErrorRefresh = "Data belum berhasil dimuat. Silakan coba lagi."
                            )
                        } else {
                            _uiState.value = DashboardUiState.Gagal(
                                pesan = "Data belum berhasil dimuat. Silakan coba lagi."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val pesan = e.message
                    ?: "Terjadi kesalahan saat memuat dashboard."

                if (dataLama != null) {
                    _uiState.value = DashboardUiState.Berhasil(
                        data = dataLama,
                        pesanErrorRefresh = pesan
                    )
                } else {
                    _uiState.value = DashboardUiState.Gagal(
                        pesan = pesan
                    )
                }
            } finally {
                muatJob = null
            }
        }
    }
}

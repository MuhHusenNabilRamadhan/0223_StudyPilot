package com.example.studypilot.ui.fitur.profil.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.local.SessionManager
import com.example.studypilot.data.modeldata.UbahProfilRequest
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.data.repositori.RepositoryAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val memuat: Boolean = true,
    val menyimpan: Boolean = false,
    val logout: Boolean = false,
    val nama: String = "",
    val programStudi: String = "",
    val email: String = "",
    val pesan: String? = null,
    val berhasilLogout: Boolean = false
)

class ProfilViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    private var muatJob: Job? = null

    init {
        muatProfil()
    }

    fun muatProfil() {
        if (muatJob?.isActive == true) return

        muatJob = viewModelScope.launch {
            try {
                // Tampilkan data cache lokal dulu agar halaman Profil langsung terbuka tanpa menunggu API.
                val cached = sessionManager.getBasicUserInfo()
                val punyaCache = cached.name.isNotBlank() ||
                        cached.email.isNotBlank() ||
                        cached.studyProgram.isNotBlank()

                if (punyaCache) {
                    _uiState.update {
                        it.copy(
                            memuat = false,
                            nama = if (it.nama.isBlank()) cached.name else it.nama,
                            programStudi = if (it.programStudi.isBlank()) cached.studyProgram else it.programStudi,
                            email = if (it.email.isBlank()) cached.email else it.email,
                            pesan = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(memuat = true, pesan = null)
                    }
                }

                when (val hasil = repositoryAuth.getProfile()) {
                    is Hasil.Sukses -> {
                        val user = hasil.data
                        sessionManager.saveBasicUserInfo(
                            name = user.nama,
                            email = user.email,
                            studyProgram = user.programStudi
                        )
                        _uiState.update { state ->
                            if (state.menyimpan) state else state.copy(
                                memuat = false,
                                nama = user.nama,
                                programStudi = user.programStudi,
                                email = user.email
                            )
                        }
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                memuat = false,
                                // Jangan tampilkan pesan 401 karena akan langsung diarahkan ke Login.
                                pesan = if (hasil.isUnauthorized || (punyaCache && !hasil.isNetworkError)) {
                                    it.pesan
                                } else {
                                    hasil.message
                                }
                            )
                        }
                    }

                    is Hasil.Loading -> Unit
                }
            } finally {
                muatJob = null
            }
        }
    }

    fun ubahNama(value: String) {
        _uiState.update { it.copy(nama = value, pesan = null) }
    }

    fun ubahProgramStudi(value: String) {
        _uiState.update { it.copy(programStudi = value, pesan = null) }
    }

    fun ubahEmail(value: String) {
        _uiState.update { it.copy(email = value, pesan = null) }
    }

    fun simpanProfil() {
        val state = _uiState.value
        if (state.menyimpan || state.logout) return

        if (state.nama.isBlank() ||
            state.programStudi.isBlank() ||
            state.email.isBlank()
        ) {
            _uiState.update {
                it.copy(pesan = "Semua data profil wajib diisi.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(menyimpan = true, pesan = null)
            }

            val request = UbahProfilRequest(
                nama = state.nama.trim(),
                programStudi = state.programStudi.trim(),
                email = state.email.trim()
            )

            when (val hasil = repositoryAuth.updateProfile(request)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            menyimpan = false,
                            nama = hasil.data.nama,
                            programStudi = hasil.data.programStudi,
                            email = hasil.data.email,
                            pesan = "Profil berhasil diperbarui."
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            menyimpan = false,
                            pesan = hasil.message
                        )
                    }
                }

                is Hasil.Loading -> Unit
            }
        }
    }

    fun logout() {
        if (_uiState.value.logout) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(logout = true, pesan = null)
            }

            val hasil = repositoryAuth.logout()
            val sesiSudahBersih = !repositoryAuth.hasActiveSession()

            _uiState.update {
                it.copy(
                    logout = false,
                    berhasilLogout = sesiSudahBersih,
                    pesan = if (sesiSudahBersih) null else (hasil as? Hasil.Gagal)?.message
                )
            }
        }
    }
}
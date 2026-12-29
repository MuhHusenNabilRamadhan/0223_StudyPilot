package com.example.studypilot.ui.fitur.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.RegisterRequest
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.data.repositori.RepositoryAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val nama: String = "",
    val programStudi: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val galatNama: String? = null,
    val galatProgramStudi: String? = null,
    val galatEmail: String? = null,
    val galatPassword: String? = null,
    val galatKonfirmasiPassword: String? = null,
    val pesanGalat: String? = null,
    val pesanBerhasil: String? = null,
    val memuat: Boolean = false,
    val berhasil: Boolean = false
)

class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())

    val uiState: StateFlow<RegisterUiState> =
        _uiState.asStateFlow()

    fun ubahNama(nilai: String) {
        _uiState.update {
            it.copy(
                nama = nilai,
                galatNama = null,
                pesanGalat = null
            )
        }
    }

    fun ubahProgramStudi(nilai: String) {
        _uiState.update {
            it.copy(
                programStudi = nilai,
                galatProgramStudi = null,
                pesanGalat = null
            )
        }
    }

    fun ubahEmail(nilai: String) {
        _uiState.update {
            it.copy(
                email = nilai,
                galatEmail = null,
                pesanGalat = null
            )
        }
    }

    fun ubahPassword(nilai: String) {
        _uiState.update {
            it.copy(
                password = nilai,
                galatPassword = null,
                galatKonfirmasiPassword = null,
                pesanGalat = null
            )
        }
    }

    fun ubahKonfirmasiPassword(nilai: String) {
        _uiState.update {
            it.copy(
                konfirmasiPassword = nilai,
                galatKonfirmasiPassword = null,
                pesanGalat = null
            )
        }
    }

    fun daftar() {
        val state = _uiState.value

        if (state.memuat || state.berhasil) return

        val email = state.email.trim()

        val galatNama = when {
            state.nama.isBlank() ->
                "Nama wajib diisi."

            state.nama.length > 100 ->
                "Nama maksimal 100 karakter."

            else -> null
        }

        val galatProgramStudi = when {
            state.programStudi.isBlank() ->
                "Program studi wajib diisi."

            state.programStudi.length > 50 ->
                "Program studi maksimal 50 karakter."

            else -> null
        }

        val galatEmail = when {
            email.isBlank() ->
                "Email wajib diisi."

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches() ->
                "Format email tidak valid."

            else -> null
        }

        val galatPassword = when {
            state.password.isBlank() ->
                "Kata sandi wajib diisi."

            state.password.length < 8 ->
                "Kata sandi minimal 8 karakter."

            else -> null
        }

        val galatKonfirmasi = when {
            state.konfirmasiPassword.isBlank() ->
                "Konfirmasi kata sandi wajib diisi."

            state.konfirmasiPassword != state.password ->
                "Konfirmasi kata sandi tidak sama."

            else -> null
        }

        if (
            galatNama != null ||
            galatProgramStudi != null ||
            galatEmail != null ||
            galatPassword != null ||
            galatKonfirmasi != null
        ) {
            _uiState.update {
                it.copy(
                    galatNama = galatNama,
                    galatProgramStudi = galatProgramStudi,
                    galatEmail = galatEmail,
                    galatPassword = galatPassword,
                    galatKonfirmasiPassword = galatKonfirmasi,
                    pesanGalat = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    memuat = true,
                    pesanGalat = null,
                    pesanBerhasil = null
                )
            }

            try {
                when (
                    val hasil = repositoryAuth.register(
                        RegisterRequest(
                            nama = state.nama.trim(),
                            programStudi = state.programStudi.trim(),
                            email = email,
                            password = state.password,
                            passwordConfirmation = state.konfirmasiPassword
                        )
                    )
                ) {
                    is Hasil.Sukses -> {
                        _uiState.update {
                            it.copy(
                                memuat = false,
                                berhasil = true,
                                pesanBerhasil = hasil.message
                                    ?: "Registrasi berhasil. Silakan login."
                            )
                        }
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                memuat = false,
                                galatNama = hasil.fieldErrors["nama"]
                                    ?.firstOrNull(),
                                galatProgramStudi =
                                    hasil.fieldErrors["program_studi"]
                                        ?.firstOrNull(),
                                galatEmail = hasil.fieldErrors["email"]
                                    ?.firstOrNull(),
                                galatPassword = hasil.fieldErrors["password"]
                                    ?.firstOrNull(),
                                galatKonfirmasiPassword =
                                    hasil.fieldErrors["password_confirmation"]
                                        ?.firstOrNull(),
                                pesanGalat = hasil.message
                            )
                        }
                    }

                    is Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                memuat = false,
                                pesanGalat =
                                    "Proses registrasi belum selesai. Silakan coba lagi."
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
                            ?: "Terjadi kesalahan saat registrasi."
                    )
                }
            }
        }
    }

    fun tandaiBerhasilDipakai() {
        _uiState.update {
            it.copy(
                berhasil = false,
                pesanBerhasil = null
            )
        }
    }
}
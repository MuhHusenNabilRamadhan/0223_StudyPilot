package com.example.studypilot.ui.fitur.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.LoginRequest
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.data.repositori.RepositoryAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val galatEmail: String? = null,
    val galatPassword: String? = null,
    val pesanGalat: String? = null,
    val galatJaringan: Boolean = false,
    val memuat: Boolean = false,
    val berhasil: Boolean = false
)

class LoginViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())

    val uiState: StateFlow<LoginUiState> =
        _uiState.asStateFlow()

    fun ubahEmail(nilai: String) {
        _uiState.update {
            it.copy(
                email = nilai,
                galatEmail = null,
                pesanGalat = null,
                galatJaringan = false
            )
        }
    }

    fun ubahPassword(nilai: String) {
        _uiState.update {
            it.copy(
                password = nilai,
                galatPassword = null,
                pesanGalat = null,
                galatJaringan = false
            )
        }
    }

    fun masuk() {
        val state = _uiState.value

        if (state.memuat || state.berhasil) return

        val email = state.email.trim()

        val galatEmail = when {
            email.isBlank() -> "Email wajib diisi."

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches() -> "Format email tidak valid."

            else -> null
        }

        val galatPassword = if (state.password.isBlank()) {
            "Kata sandi wajib diisi."
        } else {
            null
        }

        if (galatEmail != null || galatPassword != null) {
            _uiState.update {
                it.copy(
                    galatEmail = galatEmail,
                    galatPassword = galatPassword,
                    pesanGalat = null,
                    galatJaringan = false
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    memuat = true,
                    galatEmail = null,
                    galatPassword = null,
                    pesanGalat = null,
                    galatJaringan = false
                )
            }

            try {
                when (
                    val hasil = repositoryAuth.login(
                        LoginRequest(
                            email = email,
                            password = state.password
                        )
                    )
                ) {
                    is Hasil.Sukses -> {
                        _uiState.update {
                            it.copy(
                                memuat = false,
                                berhasil = true
                            )
                        }
                    }

                    is Hasil.Gagal -> {
                        val galatEmailServer =
                            hasil.fieldErrors["email"]?.firstOrNull()

                        val galatPasswordServer =
                            hasil.fieldErrors["password"]?.firstOrNull()

                        _uiState.update {
                            it.copy(
                                memuat = false,
                                galatEmail = galatEmailServer,
                                galatPassword = galatPasswordServer,
                                pesanGalat = if (
                                    galatEmailServer == null &&
                                    galatPasswordServer == null
                                ) {
                                    hasil.message
                                } else {
                                    null
                                },
                                galatJaringan = hasil.isNetworkError
                            )
                        }
                    }

                    is Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                memuat = false,
                                pesanGalat =
                                    "Proses login belum selesai. Silakan coba lagi."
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
                            ?: "Terjadi kesalahan saat login.",
                        galatJaringan = true
                    )
                }
            }
        }
    }

    fun tandaiBerhasilDipakai() {
        _uiState.update {
            it.copy(berhasil = false)
        }
    }
}
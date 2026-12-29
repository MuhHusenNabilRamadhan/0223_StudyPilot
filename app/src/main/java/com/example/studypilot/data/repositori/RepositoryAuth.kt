package com.example.studypilot.data.repositori

import com.example.studypilot.data.local.SessionManager
import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiAuth
import com.example.studypilot.domain.repositori.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class RepositoryAuth(
    private val service: ServiceApiAuth,
    private val sessionManager: SessionManager
) : BaseRepository(), AuthRepository {

    override suspend fun register(
        request: RegisterRequest
    ): Hasil<AuthDataDto> {
        val result = safeApiCall {
            service.register(request)
        }

        if (result is Hasil.Sukses) {
            val authData = result.data
            val user = authData.user

            if (authData.token.isNotBlank()) {
                try {
                    sessionManager.saveSession(
                        token = authData.token,
                        name = user.nama,
                        email = user.email,
                        studyProgram = user.programStudi
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    sessionManager.clearSession()
                    return Hasil.Gagal(
                        message = "Registrasi berhasil, tetapi gagal menyimpan sesi. Silakan login kembali."
                    )
                }
            }
        }

        return result
    }

    override suspend fun login(
        request: LoginRequest
    ): Hasil<AuthDataDto> {
        val result = safeApiCall {
            service.login(request)
        }

        if (result is Hasil.Sukses) {
            val authData = result.data
            val user = authData.user

            if (authData.token.isBlank()) {
                sessionManager.clearSession()

                return Hasil.Gagal(
                    message = "Login berhasil, tetapi token autentikasi tidak diterima."
                )
            }

            try {
                sessionManager.saveSession(
                    token = authData.token,
                    name = user.nama,
                    email = user.email,
                    studyProgram = user.programStudi
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                sessionManager.clearSession()

                return Hasil.Gagal(
                    message = "Gagal menyimpan sesi login. Silakan coba kembali."
                )
            }
        }

        return result
    }

    override suspend fun logout(): Hasil<Unit> {
        return try {
            // Batasi tunggu server 3 detik agar logout tidak pernah macet saat offline/lambat.
            withTimeoutOrNull(3_000L) {
                safeUnitApiCall {
                    service.logout()
                }
            } ?: Hasil.Gagal(
                message = "Waktu logout server habis. Sesi lokal telah dibersihkan.",
                isNetworkError = true
            )
        } finally {
            withContext(NonCancellable) {
                sessionManager.clearSession()
            }
        }
    }

    override suspend fun getProfile() =
        safeApiCall {
            service.getProfile()
        }

    override suspend fun updateProfile(
        request: UpdateProfileRequest
    ): Hasil<UserDto> {
        val result = safeApiCall {
            service.updateProfile(request)
        }

        if (result is Hasil.Sukses) {
            val user = result.data
            try {
                sessionManager.saveBasicUserInfo(
                    name = user.nama,
                    email = user.email,
                    studyProgram = user.programStudi
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Abaikan error cache lokal agar perubahan server tetap dianggap berhasil.
            }
        }

        return result
    }

    override fun hasActiveSession(): Boolean =
        !sessionManager.getCachedToken().isNullOrBlank()
}
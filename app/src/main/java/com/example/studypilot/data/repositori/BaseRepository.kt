package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.ApiResponse
import com.example.studypilot.util.ErrorHandler
import kotlinx.coroutines.CancellationException
import retrofit2.Response

abstract class BaseRepository {

    protected suspend fun <T> safeApiCall(
        call: suspend () -> Response<ApiResponse<T>>
    ): Hasil<T> {

        return try {

            val response = call()

            if (response.isSuccessful) {

                val body = response.body()

                when {

                    body == null -> Hasil.Gagal(
                        message = "Respons server kosong atau tidak valid."
                    )

                    !body.success -> {

                        val firstFieldError = body.errors
                            ?.values
                            ?.flatten()
                            ?.firstOrNull()

                        Hasil.Gagal(
                            message = firstFieldError
                                ?: body.message
                                ?: "Permintaan gagal diproses.",
                            fieldErrors = body.errors.orEmpty()
                        )
                    }

                    body.data == null -> Hasil.Gagal(
                        message = body.message
                            ?: "Data tidak ditemukan dalam respons server."
                    )

                    else -> Hasil.Sukses(
                        data = body.data,
                        message = body.message
                    )
                }

            } else {

                ErrorHandler.fromHttpCode(
                    response.code(),
                    response.errorBody()
                )
            }

        } catch (exception: CancellationException) {

            throw exception

        } catch (throwable: Throwable) {

            ErrorHandler.fromThrowable(throwable)
        }
    }

    protected suspend fun safeUnitApiCall(
        call: suspend () -> Response<ApiResponse<Unit>>
    ): Hasil<Unit> {

        return try {

            val response = call()

            if (response.isSuccessful) {

                val body = response.body()

                if (body != null && !body.success) {

                    Hasil.Gagal(
                        message = body.message
                            ?: "Permintaan gagal diproses.",
                        fieldErrors = body.errors.orEmpty()
                    )

                } else {

                    Hasil.Sukses(
                        data = Unit,
                        message = body?.message
                    )
                }

            } else {

                ErrorHandler.fromHttpCode(
                    response.code(),
                    response.errorBody()
                )
            }

        } catch (exception: CancellationException) {

            throw exception

        } catch (throwable: Throwable) {

            ErrorHandler.fromThrowable(throwable)
        }
    }
}
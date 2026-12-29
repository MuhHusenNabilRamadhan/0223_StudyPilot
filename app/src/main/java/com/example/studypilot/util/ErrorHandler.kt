package com.example.studypilot.util

import com.example.studypilot.data.repositori.Hasil
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorHandler {

    private data class ErrorEnvelope(
        val message: String? = null,
        val errors: Map<String, List<String>> = emptyMap()
    )

    fun fromThrowable(throwable: Throwable): Hasil.Gagal {
        return when (throwable) {
            is UnknownHostException,
            is ConnectException -> Hasil.Gagal(
                message = "Tidak dapat terhubung ke server. Periksa koneksi internet atau alamat server.",
                isNetworkError = true
            )

            is SocketTimeoutException -> Hasil.Gagal(
                message = "Koneksi ke server habis waktu. Silakan coba lagi.",
                isNetworkError = true
            )

            is IOException -> Hasil.Gagal(
                message = "Koneksi internet terputus. Silakan periksa jaringan Anda.",
                isNetworkError = true
            )

            is HttpException -> fromHttpCode(
                throwable.code(),
                throwable.response()?.errorBody()
            )

            is kotlinx.serialization.SerializationException -> Hasil.Gagal(
                message = "Respons dari server tidak sesuai format yang diharapkan."
            )

            else -> Hasil.Gagal(
                message = "Terjadi kendala saat memproses permintaan. Silakan coba lagi."
            )
        }
    }

    fun fromHttpCode(
        code: Int,
        errorBody: ResponseBody?
    ): Hasil.Gagal {
        val parsed = parseErrorBody(errorBody)

        val firstFieldError = parsed.errors.values
            .flatten()
            .firstOrNull()

        val serverMessage = parsed.message
            ?.takeIf { it.isNotBlank() }

        val defaultMessage = when (code) {
            400 -> "Permintaan tidak valid. Periksa kembali data Anda."
            401 -> "Sesi Anda telah berakhir. Silakan login kembali."
            403 -> "Anda tidak memiliki izin untuk mengakses fitur ini."
            404 -> "Data yang diminta tidak ditemukan."
            413 -> "Ukuran berkas melebihi batas yang diizinkan server."
            422 -> firstFieldError ?: "Validasi data gagal. Periksa kembali isian Anda."
            429 -> "Terlalu banyak permintaan. Tunggu beberapa saat dan coba lagi."
            500, 502, 504 -> "Server sedang mengalami gangguan. Silakan coba beberapa saat lagi."
            503 -> "Layanan atau Provider AI sedang tidak tersedia. Silakan coba lagi nanti."
            else -> "Terjadi kesalahan pada server (kode $code)."
        }

        val isGenericUnauthorized = serverMessage.isNullOrBlank() ||
                serverMessage.equals("Unauthenticated.", ignoreCase = true) ||
                serverMessage.equals("Unauthenticated", ignoreCase = true) ||
                serverMessage.equals("Unauthorized.", ignoreCase = true) ||
                serverMessage.equals("Unauthorized", ignoreCase = true)

        val safeMessage = when {
            code == 401 -> if (isGenericUnauthorized) {
                "Sesi Anda telah berakhir. Silakan login kembali."
            } else {
                serverMessage!!
            }

            code == 503 && serverMessage != null -> serverMessage

            code == 422 && (firstFieldError != null || serverMessage != null) ->
                firstFieldError ?: serverMessage!!

            code in 400..499 && serverMessage != null -> serverMessage

            else -> defaultMessage
        }

        return Hasil.Gagal(
            message = safeMessage,
            code = code,
            fieldErrors = parsed.errors,
            isUnauthorized = code == 401
        )
    }

    private fun parseErrorBody(
        errorBody: ResponseBody?
    ): ErrorEnvelope {
        return try {
            val raw = errorBody
                ?.use { it.string() }
                ?.takeIf { it.isNotBlank() }
                ?: return ErrorEnvelope()

            val jsonObject = JsonConfig.json
                .parseToJsonElement(raw)
                .jsonObject

            val message = jsonObject["message"]
                ?.jsonPrimitive
                ?.contentOrNull

            val errorsObject = jsonObject["errors"] as? JsonObject

            val errors = errorsObject
                ?.mapValues { (_, value) ->
                    when (value) {
                        is JsonArray -> value.mapNotNull { item ->
                            (item as? JsonPrimitive)?.contentOrNull
                        }
                        is JsonPrimitive -> listOfNotNull(value.contentOrNull)
                        else -> emptyList()
                    }
                }
                .orEmpty()

            ErrorEnvelope(
                message = message,
                errors = errors
            )
        } catch (_: Exception) {
            ErrorEnvelope()
        }
    }
}
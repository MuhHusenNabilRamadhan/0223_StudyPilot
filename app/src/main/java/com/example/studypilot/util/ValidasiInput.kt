package com.example.studypilot.util

object ValidasiInput {

    private val EMAIL_REGEX =
        Regex("""^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")

    // Batas ukuran dokumen: 20 MB
    const val MAX_DOCUMENT_BYTES: Long =
        20L * 1024L * 1024L

    // Batas ukuran gambar: 5 MB
    const val MAX_IMAGE_BYTES: Long =
        5L * 1024L * 1024L

    // Maksimal 5 gambar dalam satu unggahan
    const val MAX_IMAGE_COUNT: Int = 5

    fun isValidEmail(email: String): Boolean {
        return EMAIL_REGEX.matches(email.trim())
    }

    fun validateLogin(
        email: String,
        password: String
    ): String? {

        if (email.isBlank()) {
            return "Email wajib diisi."
        }

        if (!isValidEmail(email)) {
            return "Format email tidak valid."
        }

        if (password.isBlank()) {
            return "Password wajib diisi."
        }

        if (password.length < 6) {
            return "Password minimal 6 karakter."
        }

        return null
    }

    fun validateRegister(
        name: String,
        studyProgram: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? {

        if (name.isBlank()) {
            return "Nama lengkap wajib diisi."
        }

        if (studyProgram.isBlank()) {
            return "Program studi wajib diisi."
        }

        if (email.isBlank()) {
            return "Email wajib diisi."
        }

        if (!isValidEmail(email)) {
            return "Format email tidak valid."
        }

        if (password.length < 8) {
            return "Password minimal 8 karakter."
        }

        if (password != confirmPassword) {
            return "Konfirmasi password tidak cocok."
        }

        return null
    }
}
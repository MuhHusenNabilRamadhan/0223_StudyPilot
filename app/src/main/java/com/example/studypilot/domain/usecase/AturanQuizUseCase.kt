package com.example.studypilot.domain.usecase

object AturanQuizUseCase {

    const val JUMLAH_SOAL_QUIZ = 10
    const val POIN_PER_SOAL = 10
    const val NILAI_MAKSIMAL = 100
    const val DURASI_QUIZ_DETIK = 600

    fun hitungNilai(jumlahBenar: Int): Int {
        return (jumlahBenar.coerceIn(0, JUMLAH_SOAL_QUIZ) * POIN_PER_SOAL)
    }

    fun nextRecommendedDifficulty(
        currentDifficulty: String,
        score: Int
    ): String {
        val current = currentDifficulty.lowercase()

        return when (current) {
            "mudah" -> if (score >= 75) "sedang" else "mudah"
            "sedang" -> if (score >= 75) "sulit" else "sedang"
            "sulit" -> "sulit"
            else -> "mudah"
        }
    }
}
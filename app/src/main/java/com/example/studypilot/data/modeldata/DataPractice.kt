package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuestionOptionDto(
    val key: String = "",
    val text: String = ""
)

@Serializable
data class AssessmentQuestionDto(
    val id: Long = 0L,
    @SerialName("nomor_urut") val questionNumber: Int = 1,
    @SerialName("teks_soal") val questionText: String = "",
    @SerialName("opsi_jawaban") val optionsRaw: List<String> = emptyList()
) {
    // Konversi otomatis dari array string Laravel ["A. ...", "B. ..."]
    // menjadi List<QuestionOptionDto> yang dipakai UI Android.
    val options: List<QuestionOptionDto>
        get() = optionsRaw.mapIndexed { index, raw ->
            val trimmed = raw.trim()
            val match = Regex("^([A-Ea-e])[.)\\s]+(.+)$").find(trimmed)
            if (match != null) {
                QuestionOptionDto(
                    key = match.groupValues[1].uppercase(),
                    text = match.groupValues[2].trim()
                )
            } else {
                val fallbackKey = listOf("A", "B", "C", "D", "E").getOrElse(index) { (index + 1).toString() }
                QuestionOptionDto(key = fallbackKey, text = trimmed)
            }
        }
}

@Serializable
data class PracticeGenerateRequest(
    @SerialName("materi_id") val materialId: Long? = null,
    @SerialName("topik_id") val topicId: Long? = null,
    @SerialName("jumlah") val questionCount: Int = 5
)

@Serializable
data class PracticeSessionDto(
    @SerialName("id") val practiceId: Long = 0L,
    @SerialName("materi_id") val materialId: Long? = null,
    @SerialName("topik_id") val topicId: Long? = null,
    @SerialName("materi_judul") val title: String = "Latihan Soal",
    @SerialName("jumlah_soal") val totalQuestions: Int = 0,
    @SerialName("soal") val questions: List<AssessmentQuestionDto> = emptyList()
)

@Serializable
data class PracticeSubmitAnswerRequest(
    @SerialName("soal_id") val questionId: Long,
    @SerialName("jawaban") val selectedAnswer: String
)

@Serializable
data class PracticeAnswerFeedbackDto(
    @SerialName("question_id") val questionId: Long = 0L,
    @SerialName("selected_answer") val selectedAnswer: String = "",
    @SerialName("is_correct") val isCorrect: Boolean = false,
    @SerialName("correct_answer") val correctAnswer: String = "",
    val explanation: String = "",
    @SerialName("answered_count") val answeredCount: Int = 0,
    @SerialName("total_questions") val totalQuestions: Int = 0,
    @SerialName("current_correct_count") val currentCorrectCount: Int = 0
)

@Serializable
data class PracticeResultItemDto(
    @SerialName("nomor_urut") val questionNumber: Int = 1,
    @SerialName("teks_soal") val questionText: String = "",
    @SerialName("jawaban_mahasiswa") val selectedAnswer: String = "",
    @SerialName("kunci_jawaban") val correctAnswer: String = "",
    @SerialName("benar") val isCorrect: Boolean = false,
    @SerialName("pembahasan") val explanation: String = ""
)

@Serializable
data class PracticeResultDto(
    @SerialName("id") val practiceId: Long = 0L,
    @SerialName("materi_id") val materialId: Long? = null,
    @SerialName("topik_id") val topicId: Long? = null,
    @SerialName("materi_judul") val title: String = "Hasil Practice",
    @SerialName("jumlah_soal") val totalQuestions: Int = 0,
    @SerialName("jumlah_benar") val correctCount: Int = 0,
    @SerialName("wrong_count") val wrongCount: Int = 0,
    @SerialName("nilai") val score: Int = 0,
    @SerialName("waktu_selesai") val completedAt: String? = null,
    @SerialName("soal") val items: List<PracticeResultItemDto> = emptyList()
)
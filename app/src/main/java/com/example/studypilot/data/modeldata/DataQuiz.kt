package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuizGenerateRequest(
    @SerialName("materi_id") val materialId: Long? = null,
    @SerialName("topik_id") val topicId: Long? = null,
    @SerialName("jumlah") val questionCount: Int = 10
)

@Serializable
data class QuizSessionDto(
    @SerialName("id") val quizId: Long = 0L,
    @SerialName("materi_id") val materialId: Long? = null,
    @SerialName("topik_id") val topicId: Long? = null,
    @SerialName("materi_judul") val title: String = "Quiz Evaluasi",
    @SerialName("tingkat_kesulitan") val difficulty: String = "mudah",
    @SerialName("duration_seconds") val durationSeconds: Int = 600,
    @SerialName("jumlah_soal") val totalQuestions: Int = 10,
    @SerialName("points_per_question") val pointsPerQuestion: Int = 10,
    @SerialName("waktu_mulai") val startedAt: String? = null,
    @SerialName("waktu_selesai") val expiresAt: String? = null,
    @SerialName("soal") val questions: List<AssessmentQuestionDto> = emptyList()
)

@Serializable
data class QuizAnswerItemRequest(
    @SerialName("soal_id") val questionId: Long,
    @SerialName("jawaban") val selectedAnswer: String?
)

@Serializable
data class QuizSubmitRequest(
    @SerialName("jawaban") val answers: List<QuizAnswerItemRequest>,
    @SerialName("durasi_detik") val elapsedSeconds: Int,
    @SerialName("waktu_habis") val timedOut: Boolean = false
)

@Serializable
data class QuestionReviewDto(
    @SerialName("nomor_urut") val questionNumber: Int = 1,
    @SerialName("teks_soal") val questionText: String = "",
    @SerialName("jawaban_mahasiswa") val selectedAnswer: String? = null,
    @SerialName("kunci_jawaban") val correctAnswer: String = "",
    @SerialName("benar") val isCorrect: Boolean = false,
    @SerialName("pembahasan") val explanation: String = ""
)
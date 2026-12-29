package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuizGenerateRequest(
    @SerialName("material_id") val materialId: Long? = null,
    @SerialName("topic_id") val topicId: Long? = null
)

@Serializable
data class QuizSessionDto(
    @SerialName("quiz_id") val quizId: Long = 0L,
    @SerialName("material_id") val materialId: Long? = null,
    @SerialName("topic_id") val topicId: Long? = null,
    val title: String = "Quiz Evaluasi",
    val difficulty: String = "mudah",
    @SerialName("duration_seconds") val durationSeconds: Int = 600,
    @SerialName("total_questions") val totalQuestions: Int = 10,
    @SerialName("points_per_question") val pointsPerQuestion: Int = 10,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
    val questions: List<AssessmentQuestionDto> = emptyList()
)

@Serializable
data class QuizAnswerItemRequest(
    @SerialName("question_id") val questionId: Long,
    @SerialName("selected_answer") val selectedAnswer: String?
)

@Serializable
data class QuizSubmitRequest(
    val answers: List<QuizAnswerItemRequest>,
    @SerialName("elapsed_seconds") val elapsedSeconds: Int,
    @SerialName("timed_out") val timedOut: Boolean = false
)

@Serializable
data class QuestionReviewDto(
    @SerialName("question_number") val questionNumber: Int = 1,
    @SerialName("question_text") val questionText: String = "",
    @SerialName("selected_answer") val selectedAnswer: String? = null,
    @SerialName("correct_answer") val correctAnswer: String = "",
    @SerialName("is_correct") val isCorrect: Boolean = false,
    val explanation: String = ""
)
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
    @SerialName("question_number") val questionNumber: Int = 1,
    @SerialName("question_text") val questionText: String = "",
    val options: List<QuestionOptionDto> = emptyList()
)

@Serializable
data class PracticeGenerateRequest(
    @SerialName("material_id") val materialId: Long? = null,
    @SerialName("topic_id") val topicId: Long? = null,
    @SerialName("question_count") val questionCount: Int = 5
)

@Serializable
data class PracticeSessionDto(
    @SerialName("practice_id") val practiceId: Long = 0L,
    @SerialName("material_id") val materialId: Long? = null,
    @SerialName("topic_id") val topicId: Long? = null,
    val title: String = "Latihan Soal",
    @SerialName("total_questions") val totalQuestions: Int = 0,
    val questions: List<AssessmentQuestionDto> = emptyList()
)

@Serializable
data class PracticeSubmitAnswerRequest(
    @SerialName("question_id") val questionId: Long,
    @SerialName("selected_answer") val selectedAnswer: String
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
    @SerialName("question_number") val questionNumber: Int = 1,
    @SerialName("question_text") val questionText: String = "",
    @SerialName("selected_answer") val selectedAnswer: String = "",
    @SerialName("correct_answer") val correctAnswer: String = "",
    @SerialName("is_correct") val isCorrect: Boolean = false,
    val explanation: String = ""
)

@Serializable
data class PracticeResultDto(
    @SerialName("practice_id") val practiceId: Long = 0L,
    @SerialName("material_id") val materialId: Long? = null,
    @SerialName("topic_id") val topicId: Long? = null,
    val title: String = "Hasil Practice",
    @SerialName("total_questions") val totalQuestions: Int = 0,
    @SerialName("correct_count") val correctCount: Int = 0,
    @SerialName("wrong_count") val wrongCount: Int = 0,
    val score: Int = 0,
    @SerialName("completed_at") val completedAt: String? = null,
    val items: List<PracticeResultItemDto> = emptyList()
)
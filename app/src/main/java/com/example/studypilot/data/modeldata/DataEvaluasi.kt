package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EvaluationDto(
    val id: Long = 0L,
    @SerialName("quiz_id") val quizId: Long = 0L,
    @SerialName("material_id") val materialId: Long? = null,
    @SerialName("topic_id") val topicId: Long? = null,
    val title: String = "Hasil Evaluasi",
    @SerialName("topic_title") val topicTitle: String? = null,
    val score: Int = 0,
    @SerialName("max_score") val maxScore: Int = 100,
    @SerialName("correct_count") val correctCount: Int = 0,
    @SerialName("wrong_count") val wrongCount: Int = 0,
    @SerialName("total_questions") val totalQuestions: Int = 0,
    @SerialName("elapsed_seconds") val elapsedSeconds: Int = 0,
    @SerialName("mastery_percentage") val masteryPercentage: Float = 0f,
    @SerialName("mastery_category")
    val masteryCategory: String = "Belum Menguasai",
    val difficulty: String = "mudah",
    @SerialName("next_recommended_difficulty")
    val nextRecommendedDifficulty: String? = null,
    @SerialName("next_difficulty") val nextDifficulty: String? = null,
    @SerialName("ability_analysis") val abilityAnalysis: String = "",
    val feedback: String? = null,
    @SerialName("learning_recommendations")
    val learningRecommendations: List<RecommendationDto> = emptyList(),
    @SerialName("question_reviews")
    val questionReviews: List<QuestionReviewDto> = emptyList(),
    val reviews: List<QuestionReviewDto> = emptyList(),
    @SerialName("created_at") val createdAt: String? = null
)
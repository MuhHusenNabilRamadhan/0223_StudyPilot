package com.example.studypilot.data.remote.service

import com.example.studypilot.data.modeldata.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ServiceApiQuiz {

    @POST("quiz/generate")
    suspend fun generateQuiz(
        @Body request: QuizGenerateRequest
    ): Response<ApiResponse<QuizSessionDto>>

    @POST("quiz/{id}/submit")
    suspend fun submitQuiz(
        @Path("id") quizId: Long,
        @Body request: QuizSubmitRequest
    ): Response<ApiResponse<EvaluationDto>>

    @GET("quiz/{id}/result")
    suspend fun getQuizResult(
        @Path("id") quizId: Long
    ): Response<ApiResponse<EvaluationDto>>

    @GET("evaluations/{id}")
    suspend fun getEvaluationDetail(
        @Path("id") evaluationId: Long
    ): Response<ApiResponse<EvaluationDto>>
}

package com.example.studypilot.data.remote.service

import com.example.studypilot.data.modeldata.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ServiceApiPractice {

    @POST("practice/generate")
    suspend fun generatePractice(
        @Body request: PracticeGenerateRequest
    ): Response<ApiResponse<PracticeSessionDto>>

    @POST("practice/{id}/submit-answer")
    suspend fun submitPracticeAnswer(
        @Path("id") practiceId: Long,
        @Body request: PracticeSubmitAnswerRequest
    ): Response<ApiResponse<PracticeAnswerFeedbackDto>>

    @GET("practice/{id}/result")
    suspend fun getPracticeResult(
        @Path("id") practiceId: Long
    ): Response<ApiResponse<PracticeResultDto>>
}

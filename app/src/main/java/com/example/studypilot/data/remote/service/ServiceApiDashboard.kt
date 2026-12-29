package com.example.studypilot.data.remote.service

import com.example.studypilot.data.modeldata.*
import retrofit2.Response
import retrofit2.http.GET

interface ServiceApiDashboard {

    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DashboardDto>>

    @GET("recommendations")
    suspend fun getRecommendations(): Response<ApiResponse<List<RecommendationDto>>>

    @GET("learning-progress")
    suspend fun getLearningProgress(): Response<ApiResponse<LearningProgressDto>>

    @GET("learning-history")
    suspend fun getLearningHistory(): Response<ApiResponse<LearningHistoryDto>>
}

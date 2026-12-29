package com.example.studypilot.data.remote.service

import com.example.studypilot.data.modeldata.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiTopik {

    @POST("courses/{course_id}/topics")
    suspend fun createTopic(
        @Path("course_id") courseId: Long,
        @Body request: TopicRequest
    ): Response<ApiResponse<TopicDto>>

    @GET("courses/{course_id}/topics")
    suspend fun getTopics(
        @Path("course_id") courseId: Long
    ): Response<ApiResponse<List<TopicDto>>>

    @GET("topics/{id}")
    suspend fun getTopicDetail(
        @Path("id") id: Long
    ): Response<ApiResponse<TopicDto>>

    @PUT("topics/{id}")
    suspend fun updateTopic(
        @Path("id") id: Long,
        @Body request: TopicRequest
    ): Response<ApiResponse<TopicDto>>

    @DELETE("topics/{id}")
    suspend fun deleteTopic(
        @Path("id") id: Long
    ): Response<ApiResponse<Unit>>

    @GET("courses/{course_id}/topics/search")
    suspend fun searchTopics(
        @Path("course_id") courseId: Long,
        @Query("q") keyword: String
    ): Response<ApiResponse<List<TopicDto>>>
}
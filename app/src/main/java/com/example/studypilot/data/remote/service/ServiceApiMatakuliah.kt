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

interface ServiceApiMataKuliah {

    @POST("courses")
    suspend fun createCourse(
        @Body request: CourseRequest
    ): Response<ApiResponse<CourseDto>>

    @GET("courses")
    suspend fun getCourses(): Response<ApiResponse<List<CourseDto>>>

    @GET("courses/{id}")
    suspend fun getCourseDetail(
        @Path("id") id: Long
    ): Response<ApiResponse<CourseDto>>

    @PUT("courses/{id}")
    suspend fun updateCourse(
        @Path("id") id: Long,
        @Body request: CourseRequest
    ): Response<ApiResponse<CourseDto>>

    @DELETE("courses/{id}")
    suspend fun deleteCourse(
        @Path("id") id: Long
    ): Response<ApiResponse<Unit>>

    @GET("courses/search")
    suspend fun searchCourses(
        @Query("q") keyword: String
    ): Response<ApiResponse<List<CourseDto>>>
}

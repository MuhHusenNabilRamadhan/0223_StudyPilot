package com.example.studypilot.data.remote.service

import com.example.studypilot.data.modeldata.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiMateri {

    @POST("topics/{topic_id}/materials")
    suspend fun createTextMaterial(
        @Path("topic_id") topicId: Long,
        @Body request: MaterialTextCreateRequest
    ): Response<ApiResponse<List<MaterialDto>>>

    @Multipart
    @POST("topics/{topic_id}/materials")
    suspend fun createMultipartMaterial(
        @Path("topic_id") topicId: Long,
        @Part("judul_materi") title: RequestBody,
        @Part("source_type") sourceType: RequestBody,
        @Part files: List<MultipartBody.Part>
    ): Response<ApiResponse<List<MaterialDto>>>

    @GET("topics/{topic_id}/materials")
    suspend fun getMaterials(
        @Path("topic_id") topicId: Long
    ): Response<ApiResponse<List<MaterialDto>>>

    @GET("materials/{id}")
    suspend fun getMaterialDetail(
        @Path("id") id: Long
    ): Response<ApiResponse<MaterialDto>>

    @PUT("materials/{id}")
    suspend fun updateMaterial(
        @Path("id") id: Long,
        @Body request: MaterialUpdateRequest
    ): Response<ApiResponse<MaterialDto>>

    @DELETE("materials/{id}")
    suspend fun deleteMaterial(
        @Path("id") id: Long
    ): Response<ApiResponse<Unit>>

    @GET("topics/{topic_id}/materials/search")
    suspend fun searchMaterials(
        @Path("topic_id") topicId: Long,
        @Query("q") keyword: String
    ): Response<ApiResponse<List<MaterialDto>>>

    @GET("materials/{id}/file")
    suspend fun getMaterialFile(
        @Path("id") id: Long
    ): Response<ApiResponse<MaterialFileDto>>

    @Multipart
    @POST("materials/{id}/file")
    suspend fun uploadMaterialFile(
        @Path("id") id: Long,
        @Part("source_type") sourceType: RequestBody,
        @Part files: List<MultipartBody.Part>
    ): Response<ApiResponse<MaterialDto>>

    @GET("materials/{id}/processing-status")
    suspend fun getProcessingStatus(
        @Path("id") id: Long
    ): Response<ApiResponse<ProcessingStatusDto>>

    @POST("materials/{id}/process")
    suspend fun processMaterial(
        @Path("id") id: Long
    ): Response<ApiResponse<ProcessingStatusDto>>
}
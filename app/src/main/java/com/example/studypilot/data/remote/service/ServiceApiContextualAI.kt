package com.example.studypilot.data.remote.service

import com.example.studypilot.data.modeldata.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ServiceApiContextualAI {

    @POST("materials/{id}/contextual-chat")
    suspend fun sendContextualChat(
        @Path("id") materialId: Long,
        @Body request: ContextualChatRequest
    ): Response<ApiResponse<ContextualChatResponseDto>>

    @GET("materials/{id}/conversations")
    suspend fun getContextualConversations(
        @Path("id") materialId: Long
    ): Response<ApiResponse<List<ConversationSummaryDto>>>
}

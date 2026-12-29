package com.example.studypilot.data.remote.service

import com.example.studypilot.data.modeldata.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ServiceApiRuleBasedAI {

    @POST("rule-based/chat")
    suspend fun sendRuleBasedChat(
        @Body request: RuleBasedChatRequest
    ): Response<ApiResponse<RuleBasedChatResponseDto>>

    @GET("rule-based/conversations")
    suspend fun getRuleBasedConversations():
            Response<ApiResponse<List<ConversationSummaryDto>>>

    @GET("rule-based/conversations/{id}")
    suspend fun getRuleBasedConversationDetail(
        @Path("id") id: Long
    ): Response<ApiResponse<ConversationDetailDto>>
}

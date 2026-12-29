package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiContextualAI
import com.example.studypilot.data.remote.service.ServiceApiRuleBasedAI
import com.example.studypilot.domain.repositori.AIRepository

class RepositoryAI(
    private val serviceRuleBased: ServiceApiRuleBasedAI,
    private val serviceContextual: ServiceApiContextualAI
) : BaseRepository(), AIRepository {

    override suspend fun sendRuleBasedChat(request: RuleBasedChatRequest) =
        safeApiCall { serviceRuleBased.sendRuleBasedChat(request) }

    override suspend fun getRuleBasedConversations() =
        safeApiCall { serviceRuleBased.getRuleBasedConversations() }

    override suspend fun getRuleBasedConversationDetail(id: Int) =
        safeApiCall { serviceRuleBased.getRuleBasedConversationDetail(id.toLong()) }

    override suspend fun sendContextualChat(
        materialId: Int,
        request: ContextualChatRequest
    ) = safeApiCall { serviceContextual.sendContextualChat(materialId.toLong(), request) }

    override suspend fun getContextualConversations(materialId: Int) =
        safeApiCall { serviceContextual.getContextualConversations(materialId.toLong()) }
}
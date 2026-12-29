package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RuleBasedChatRequest(
    @SerialName("conversation_id") val conversationId: Long? = null,
    val message: String
)

@Serializable
data class ContextualChatRequest(
    @SerialName("conversation_id") val conversationId: Long? = null,
    val message: String
) {
    constructor(
        materiId: Int,
        percakapanId: Int?,
        pesan: String
    ) : this(
        conversationId = percakapanId?.toLong(),
        message = pesan
    )
}

@Serializable
data class ChatMessageDto(
    val id: Long = 0L,
    val sender: String = "assistant",
    val content: String = "",
    @SerialName("found_in_material") val foundInMaterial: Boolean? = null,
    @SerialName("created_at") val createdAt: String? = null
) {
    val isUser: Boolean
        get() = sender.equals("user", ignoreCase = true) ||
                sender.equals("student", ignoreCase = true)
}

@Serializable
data class ConversationSummaryDto(
    val id: Long = 0L,
    val title: String = "Percakapan",
    @SerialName("last_message") val lastMessage: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val messages: List<ChatMessageDto> = emptyList()
)

@Serializable
data class ConversationDetailDto(
    val id: Long = 0L,
    val title: String = "Percakapan",
    val messages: List<ChatMessageDto> = emptyList()
)

@Serializable
data class RuleBasedChatResponseDto(
    @SerialName("conversation_id") val conversationId: Long = 0L,
    val title: String? = null,
    @SerialName("user_message") val userMessage: ChatMessageDto? = null,
    @SerialName("assistant_message") val assistantMessage: ChatMessageDto? = null
)

@Serializable
data class ContextualChatResponseDto(
    @SerialName("conversation_id") val conversationId: Long = 0L,
    @SerialName("material_id") val materialId: Long = 0L,
    @SerialName("found_in_material") val foundInMaterial: Boolean = true,
    @SerialName("user_message") val userMessage: ChatMessageDto? = null,
    @SerialName("assistant_message") val assistantMessage: ChatMessageDto? = null
)

typealias ChatRequest = ContextualChatRequest
typealias ChatResult = ContextualChatResponseDto
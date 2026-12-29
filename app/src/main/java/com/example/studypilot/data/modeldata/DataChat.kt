package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RuleBasedChatRequest(
    @SerialName("percakapan_id") val conversationId: Long? = null,
    @SerialName("pesan") val message: String
)

@Serializable
data class ContextualChatRequest(
    @SerialName("percakapan_id") val conversationId: Long? = null,
    @SerialName("pesan") val message: String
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
    @SerialName("peran") val sender: String = "ai",
    @SerialName("isi") val content: String = "",
    @SerialName("bersumber_materi") val foundInMaterial: Boolean? = null,
    @SerialName("created_at") val createdAt: String? = null
) {
    val isUser: Boolean
        get() = sender.equals("mahasiswa", ignoreCase = true) ||
                sender.equals("user", ignoreCase = true) ||
                sender.equals("student", ignoreCase = true)
}

@Serializable
data class ConversationSummaryDto(
    val id: Long = 0L,
    @SerialName("judul") val title: String = "Percakapan",
    @SerialName("last_message") val lastMessage: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("pesan") val messages: List<ChatMessageDto> = emptyList()
)

@Serializable
data class ConversationDetailDto(
    val id: Long = 0L,
    @SerialName("judul") val title: String = "Percakapan",
    @SerialName("pesan") val messages: List<ChatMessageDto> = emptyList()
)

@Serializable
data class RuleBasedChatResponseDto(
    @SerialName("percakapan") val percakapan: ConversationSummaryDto? = null,
    @SerialName("pesan_mahasiswa") val userMessage: ChatMessageDto? = null,
    @SerialName("pesan_ai") val assistantMessage: ChatMessageDto? = null,
    @SerialName("bersumber_materi") val foundInMaterial: Boolean = false
) {
    val conversationId: Long
        get() = percakapan?.id ?: 0L

    val title: String?
        get() = percakapan?.title
}

@Serializable
data class ContextualChatResponseDto(
    @SerialName("percakapan") val percakapan: ConversationSummaryDto? = null,
    @SerialName("pesan_mahasiswa") val userMessage: ChatMessageDto? = null,
    @SerialName("pesan_ai") val assistantMessage: ChatMessageDto? = null,
    @SerialName("bersumber_materi") val foundInMaterial: Boolean = true
) {
    val conversationId: Long
        get() = percakapan?.id ?: 0L

    val materialId: Long
        get() = 0L
}

typealias ChatRequest = ContextualChatRequest
typealias ChatResult = ContextualChatResponseDto
package com.example.aishoppingassistant.domain.usecase

import com.example.aishoppingassistant.domain.model.ChatMessage
import com.example.aishoppingassistant.domain.model.ChatResponse
import com.example.aishoppingassistant.domain.repository.ChatBotRepository
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(
    private val repository: ChatBotRepository
) {
    suspend operator fun invoke(
        message: String,
        context: List<ChatMessage> = emptyList()
    ): Result<ChatResponse> = repository.sendMessage(message, context)
}

class GetRecommendationsUseCase @Inject constructor(
    private val repository: ChatBotRepository
) {
    suspend operator fun invoke(userPreferences: String): Result<ChatResponse> =
        repository.getRecommendations(userPreferences)
}

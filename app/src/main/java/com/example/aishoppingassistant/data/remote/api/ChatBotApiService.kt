package com.example.aishoppingassistant.data.remote.api

import com.example.aishoppingassistant.data.remote.dto.ChatRequest
import com.example.aishoppingassistant.data.remote.dto.ChatResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ChatBotApiService {

    @POST("chatbot/ask")
    suspend fun sendMessage(@Body request: ChatRequest): Response<ChatResponse>

    @POST("chatbot/recommend")
    suspend fun getRecommendations(@Body request: ChatRequest): Response<ChatResponse>
}

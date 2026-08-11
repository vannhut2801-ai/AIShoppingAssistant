package com.example.aishoppingassistant.domain.model

data class ChatResponse(
    val reply: String,
    val suggestions: List<String>
)

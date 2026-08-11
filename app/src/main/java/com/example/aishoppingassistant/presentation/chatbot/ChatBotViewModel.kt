package com.example.aishoppingassistant.presentation.chatbot

import com.example.aishoppingassistant.R
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.ChatMessage
import com.example.aishoppingassistant.domain.usecase.SendChatMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatBotViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sendChatMessageUseCase: SendChatMessageUseCase
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val userMessage = ChatMessage("user", text)
        _messages.value = _messages.value + userMessage

        viewModelScope.launch {
            _isLoading.value = true
            sendChatMessageUseCase(text, _messages.value.dropLast(1))
                .onSuccess { response ->
                    val botMessage = ChatMessage("assistant", response.reply)
                    _messages.value = _messages.value + botMessage
                }
                .onFailure {
                    _messages.value = _messages.value +
                        ChatMessage("assistant", context.getString(R.string.str_xin_lỗi_tôi_đang_52052b))
                }
            _isLoading.value = false
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
    }
}

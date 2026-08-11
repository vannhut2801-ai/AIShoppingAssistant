package com.example.aishoppingassistant.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.ChatMessage
import com.example.aishoppingassistant.domain.repository.AuthRepository
import com.example.aishoppingassistant.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private var currentUserId: String = ""

    fun loadMessages(userId: String) {
        currentUserId = userId
        viewModelScope.launch {
            chatRepository.getMessages(userId).collect { msgList ->
                _messages.value = msgList
            }
        }
    }

    fun loadAllChats() {
        viewModelScope.launch {
            chatRepository.getAllChats().collect { msgList ->
                _messages.value = msgList
            }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val userId = currentUserId.ifBlank { authRepository.getCurrentUserId() ?: return }
        viewModelScope.launch {
            _isSending.value = true
            val chatMessage = ChatMessage(
                userId = userId,
                message = text.trim(),
                timestamp = System.currentTimeMillis(),
                isAdmin = false
            )
            chatRepository.sendMessage(chatMessage)
            _isSending.value = false
        }
    }

    fun sendAdminMessage(userId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isSending.value = true
            val chatMessage = ChatMessage(
                userId = userId,
                message = text.trim(),
                timestamp = System.currentTimeMillis(),
                isAdmin = true
            )
            chatRepository.sendMessage(chatMessage)
            _isSending.value = false
        }
    }
}

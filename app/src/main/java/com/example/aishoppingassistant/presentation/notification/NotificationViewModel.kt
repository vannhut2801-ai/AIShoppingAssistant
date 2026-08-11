package com.example.aishoppingassistant.presentation.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.AppNotification
import com.example.aishoppingassistant.domain.repository.NotificationRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount = _unreadCount.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _notifications.value = notificationRepository.getNotifications(userId)
                _unreadCount.value = notificationRepository.getUnreadCount(userId)
            } catch (_: Exception) { }
            _isLoading.value = false
        }
    }

    fun markAsRead(notification: AppNotification) {
        if (!notification.isRead) {
            viewModelScope.launch {
                notificationRepository.markAsRead(notification.id)
                loadNotifications()
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            notificationRepository.markAllAsRead(userId)
            loadNotifications()
        }
    }
}

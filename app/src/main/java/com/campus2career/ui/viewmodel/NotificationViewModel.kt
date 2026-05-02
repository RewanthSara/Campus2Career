package com.campus2career.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.Notification
import com.campus2career.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun loadNotifications(userId: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = notificationRepository.getNotifications(userId)
            _notifications.value = result.data ?: emptyList()
            _unreadCount.value = notificationRepository.getUnreadCount(userId)
            _loading.value = false
        }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            notificationRepository.markAsRead(id)
            _notifications.update { list ->
                list.map { if (it.id == id) it.copy(isRead = true) else it }
            }
            _unreadCount.update { (it - 1).coerceAtLeast(0) }
        }
    }

    fun markAllAsRead(userId: String) {
        viewModelScope.launch {
            notificationRepository.markAllAsRead(userId)
            _notifications.update { list -> list.map { it.copy(isRead = true) } }
            _unreadCount.value = 0
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            notificationRepository.deleteNotification(id)
            _notifications.update { list -> list.filter { it.id != id } }
        }
    }
}

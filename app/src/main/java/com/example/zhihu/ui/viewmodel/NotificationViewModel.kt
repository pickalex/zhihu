package com.example.zhihu.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zhihu.data.local.entity.NotificationEntity
import com.example.zhihu.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 消息通知 UI 状态
 */
data class NotificationUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val notifications: List<NotificationEntity> = emptyList(),
    val unreadCount: Int = 0,
    val selectedType: String = "all", // all, like, comment, follow, system
    val error: String? = null
)

/**
 * 消息通知 ViewModel
 */
@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()
    
    init {
        // 监听通知数据
        viewModelScope.launch {
            notificationRepository.getAllNotificationsFlow().collect { notifications ->
                _uiState.update { 
                    it.copy(
                        notifications = notifications,
                        isLoading = false
                    )
                }
            }
        }
        
        // 监听未读数量
        viewModelScope.launch {
            notificationRepository.getUnreadCountFlow().collect { count ->
                _uiState.update { it.copy(unreadCount = count) }
            }
        }
        
        // 初始加载
        refreshNotifications()
    }
    
    /**
     * 刷新通知
     */
    fun refreshNotifications() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            
            notificationRepository.refreshNotifications()
                .onSuccess {
                    _uiState.update { it.copy(isRefreshing = false) }
                }
                .onFailure { throwable ->
                    _uiState.update { 
                        it.copy(
                            isRefreshing = false,
                            error = throwable.message
                        )
                    }
                }
        }
    }
    
    /**
     * 选择类型筛选
     */
    fun selectType(type: String) {
        _uiState.update { it.copy(selectedType = type) }
        
        viewModelScope.launch {
            if (type == "all") {
                notificationRepository.getAllNotificationsFlow().collect { notifications ->
                    _uiState.update { it.copy(notifications = notifications) }
                }
            } else {
                notificationRepository.getNotificationsByTypeFlow(type).collect { notifications ->
                    _uiState.update { it.copy(notifications = notifications) }
                }
            }
        }
    }
    
    /**
     * 标记为已读
     */
    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId)
        }
    }
    
    /**
     * 标记全部已读
     */
    fun markAllAsRead() {
        viewModelScope.launch {
            notificationRepository.markAllAsRead()
        }
    }
    
    /**
     * 删除通知
     */
    fun deleteNotification(notification: NotificationEntity) {
        viewModelScope.launch {
            notificationRepository.deleteNotification(notification)
        }
    }
    
    /**
     * 清除错误
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

package com.example.zhihu.data.repository

import com.example.zhihu.data.local.dao.NotificationDao
import com.example.zhihu.data.local.entity.NotificationEntity
import com.example.zhihu.data.remote.MockDataProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 通知消息 Repository
 */
@Singleton
class NotificationRepository @Inject constructor(
    private val notificationDao: NotificationDao
) {
    
    /**
     * 获取所有通知
     */
    fun getAllNotificationsFlow(): Flow<List<NotificationEntity>> {
        return notificationDao.getAllNotifications()
    }
    
    /**
     * 根据类型获取通知
     */
    fun getNotificationsByTypeFlow(type: String): Flow<List<NotificationEntity>> {
        return notificationDao.getNotificationsByType(type)
    }
    
    /**
     * 获取未读数量
     */
    fun getUnreadCountFlow(): Flow<Int> {
        return notificationDao.getUnreadCount()
    }
    
    /**
     * 刷新通知列表
     */
    suspend fun refreshNotifications(): Result<List<NotificationEntity>> {
        return try {
            delay(500)
            val notifications = MockDataProvider.generateNotifications(20)
            notificationDao.insertNotifications(notifications)
            Result.success(notifications)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 标记为已读
     */
    suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            notificationDao.markAsRead(notificationId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 标记全部已读
     */
    suspend fun markAllAsRead(): Result<Unit> {
        return try {
            notificationDao.markAllAsRead()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 删除通知
     */
    suspend fun deleteNotification(notification: NotificationEntity): Result<Unit> {
        return try {
            notificationDao.deleteNotification(notification)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

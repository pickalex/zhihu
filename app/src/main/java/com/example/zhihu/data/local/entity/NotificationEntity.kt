package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 通知消息实体类
 */
@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey
    val id: String,
    val type: String, // like, comment, follow, system
    val title: String,
    val content: String,
    val senderAvatar: String,
    val senderName: String,
    val targetId: String? = null,
    val targetType: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

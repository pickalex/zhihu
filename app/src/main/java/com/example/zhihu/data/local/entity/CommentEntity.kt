package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 评论实体类
 */
@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey
    val id: String,
    val targetId: String, // 回答ID或文章ID
    val targetType: String, // "answer" 或 "article"
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val likeCount: Int = 0,
    val replyCount: Int = 0,
    val isLiked: Boolean = false,
    val parentId: String? = null, // 父评论ID，用于回复
    val createdAt: Long = System.currentTimeMillis()
)

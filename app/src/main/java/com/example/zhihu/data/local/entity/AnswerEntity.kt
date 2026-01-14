package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 回答实体类
 */
@Entity(tableName = "answers")
data class AnswerEntity(
    @PrimaryKey
    val id: String,
    val questionId: String,
    val questionTitle: String,
    val content: String,
    val excerpt: String, // 摘要
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val authorHeadline: String = "",
    val voteUpCount: Int = 0,
    val voteDownCount: Int = 0,
    val commentCount: Int = 0,
    val isVotedUp: Boolean = false,
    val isVotedDown: Boolean = false,
    val isFavorited: Boolean = false,
    val imageUrls: String = "", // 逗号分隔的图片URL
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 问题实体类
 */
@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val answerCount: Int = 0,
    val followerCount: Int = 0,
    val viewCount: Int = 0,
    val isAnonymous: Boolean = false,
    val topicIds: String = "", // 逗号分隔的话题ID
    val topicNames: String = "", // 逗号分隔的话题名称
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

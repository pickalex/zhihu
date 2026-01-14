package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 话题实体类
 */
@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val avatarUrl: String,
    val introduction: String,
    val questionCount: Int = 0,
    val followerCount: Int = 0,
    val isFollowed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 用户实体类
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val avatarUrl: String,
    val headline: String, // 用户简介
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val answerCount: Int = 0,
    val articleCount: Int = 0,
    val isFollowed: Boolean = false,
    val gender: Int = 0, // 0: 未知, 1: 男, 2: 女
    val badge: String? = null, // 认证标识
    val createdAt: Long = System.currentTimeMillis()
)

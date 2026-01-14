package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 热榜条目实体类
 */
@Entity(tableName = "hot_list")
data class HotListEntity(
    @PrimaryKey
    val id: String,
    val rank: Int,
    val title: String,
    val excerpt: String,
    val imageUrl: String? = null,
    val hotValue: Long = 0,
    val answerCount: Int = 0,
    val questionId: String,
    val category: String = "全站", // 热榜分类
    val labelType: String? = null, // 标签类型：新、热、沸等
    val createdAt: Long = System.currentTimeMillis()
)

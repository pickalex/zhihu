package com.example.zhihu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 搜索历史实体类
 */
@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey
    val keyword: String,
    val searchCount: Int = 1,
    val lastSearchAt: Long = System.currentTimeMillis()
)

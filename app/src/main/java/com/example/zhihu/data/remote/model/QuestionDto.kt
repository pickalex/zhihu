package com.example.zhihu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 问题网络模型
 */
data class QuestionDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("detail")
    val detail: String = "",
    @SerializedName("author")
    val author: UserDto? = null,
    @SerializedName("answer_count")
    val answerCount: Int = 0,
    @SerializedName("follower_count")
    val followerCount: Int = 0,
    @SerializedName("view_count")
    val viewCount: Int = 0,
    @SerializedName("is_anonymous")
    val isAnonymous: Boolean = false,
    @SerializedName("topics")
    val topics: List<TopicDto> = emptyList(),
    @SerializedName("created_at")
    val createdAt: Long = 0,
    @SerializedName("updated_at")
    val updatedAt: Long = 0
)

package com.example.zhihu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 话题网络模型
 */
data class TopicDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("avatar_url")
    val avatarUrl: String = "",
    @SerializedName("introduction")
    val introduction: String = "",
    @SerializedName("questions_count")
    val questionsCount: Int = 0,
    @SerializedName("followers_count")
    val followersCount: Int = 0,
    @SerializedName("is_followed")
    val isFollowed: Boolean = false
)

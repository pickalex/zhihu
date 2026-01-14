package com.example.zhihu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 用户网络模型
 */
data class UserDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("avatar_url")
    val avatarUrl: String,
    @SerializedName("headline")
    val headline: String = "",
    @SerializedName("follower_count")
    val followerCount: Int = 0,
    @SerializedName("following_count")
    val followingCount: Int = 0,
    @SerializedName("answer_count")
    val answerCount: Int = 0,
    @SerializedName("article_count")
    val articleCount: Int = 0,
    @SerializedName("is_followed")
    val isFollowed: Boolean = false,
    @SerializedName("gender")
    val gender: Int = 0,
    @SerializedName("badge")
    val badge: String? = null
) {
    companion object {}
}

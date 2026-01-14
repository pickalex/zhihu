package com.example.zhihu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 回答网络模型
 */
data class AnswerDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("question")
    val question: QuestionDto? = null,
    @SerializedName("content")
    val content: String = "",
    @SerializedName("excerpt")
    val excerpt: String = "",
    @SerializedName("author")
    val author: UserDto? = null,
    @SerializedName("voteup_count")
    val voteUpCount: Int = 0,
    @SerializedName("comment_count")
    val commentCount: Int = 0,
    @SerializedName("is_votedUp")
    val isVotedUp: Boolean = false,
    @SerializedName("is_favorited")
    val isFavorited: Boolean = false,
    @SerializedName("thumbnail")
    val thumbnail: String? = null,
    @SerializedName("created_at")
    val createdAt: Long = 0,
    @SerializedName("updated_at")
    val updatedAt: Long = 0
)

package com.example.zhihu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 评论网络模型
 */
data class CommentDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("content")
    val content: String,
    @SerializedName("author")
    val author: UserDto,
    @SerializedName("like_count")
    val likeCount: Int = 0,
    @SerializedName("reply_count")
    val replyCount: Int = 0,
    @SerializedName("is_liked")
    val isLiked: Boolean = false,
    @SerializedName("reply_to")
    val replyTo: CommentDto? = null,
    
    /**
     * 对当前评论的回复列表（嵌套数组）
     */
    @SerializedName("replies")
    val replies: List<CommentDto> = emptyList(),

    @SerializedName("created_at")
    val createdAt: Long = 0
)

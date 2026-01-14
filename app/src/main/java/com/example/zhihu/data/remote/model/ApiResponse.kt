package com.example.zhihu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 通用 API 响应包装类
 */
data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean = true,
    @SerializedName("code")
    val code: Int = 0,
    @SerializedName("message")
    val message: String = "",
    @SerializedName("data")
    val data: T? = null
)

/**
 * 分页响应
 */
data class PagedResponse<T>(
    @SerializedName("items")
    val items: List<T> = emptyList(),
    @SerializedName("paging")
    val paging: Paging = Paging()
)

/**
 * 分页信息
 */
data class Paging(
    @SerializedName("is_end")
    val isEnd: Boolean = false,
    @SerializedName("next")
    val next: String? = null,
    @SerializedName("previous")
    val previous: String? = null,
    @SerializedName("totals")
    val totals: Int = 0
)

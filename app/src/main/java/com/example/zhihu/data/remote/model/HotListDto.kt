package com.example.zhihu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 热榜网络模型
 */
data class HotListDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("target")
    val target: HotTarget,
    @SerializedName("detail_text")
    val detailText: String = "",
    @SerializedName("trend")
    val trend: Int = 0, // 0: 不变, 1: 上升, -1: 下降
    @SerializedName("label")
    val label: HotLabel? = null,
    @SerializedName("rank")
    val rank: Int = 0
)

data class HotTarget(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("excerpt")
    val excerpt: String = "",
    @SerializedName("answer_count")
    val answerCount: Int = 0,
    @SerializedName("thumbnail")
    val thumbnail: String? = null
)

data class HotLabel(
    @SerializedName("type")
    val type: String, // "new", "hot", "boiling"
    @SerializedName("text")
    val text: String
)

package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchArticleRequest(
    var keywords: String? = null,
    /**
     * 过滤枚举（heat 热度； availableTime 最新）
     */
    var field: String? = null,
    /**
     * 排序 true 正序； false 倒叙
     */
    var order: Boolean? = false,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
)
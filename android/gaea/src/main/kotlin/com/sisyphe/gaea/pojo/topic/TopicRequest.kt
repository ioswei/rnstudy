package com.sisyphe.gaea.pojo.topic

import kotlinx.serialization.Serializable

@Serializable
data class TopicRankingListRequest(
    /**
     * 1 今日热门； 2 本周热门； 3 本月热门； 4 整体热度
     */
    var categoryCode: String,
    var type: Int,
)

@Serializable
data class TopicDetailRequest(var tagCode: String)

@Serializable
data class TopicDetailListRequest(
    var tagCode: String,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    /**
     * null 默认排序； 1 销量排序  2时间排序
     */
    var type: Int? = null,
)

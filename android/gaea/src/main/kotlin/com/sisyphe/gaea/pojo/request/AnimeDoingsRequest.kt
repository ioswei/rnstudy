package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 全部活动页
 */
@Serializable
data class AnimeDoingsRequest(
    /**
     * 页码
     */
    var pageNum: Int = 1,

    /**
     * 状态 0 进行中 1 已结束
     */
    var status: Int = 0,
)
package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 我的书摘书评顶部的统计数据
 */
@Serializable
data class ReviewStaticResponse(var data: ReviewStaticEntity = ReviewStaticEntity()) : SuperResponse()


@Serializable
data class ReviewStaticEntity(
    /**
     * 开始天数
     */
    var beginDayCount: Int = 0,

    /**
     * 书本总数
     */
    var booksCount: Int = 0,

    var type: Int = 0
)

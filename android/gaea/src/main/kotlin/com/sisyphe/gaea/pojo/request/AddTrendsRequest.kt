package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class AddTrendsRequest(
    /**
     * 阅读动态
     */
    var remarks: String = "",
    /**
     * 位置
     */
    var seat: String = "",
    /**
     * 关联资源spu
     */
    var spuCode: String = "",
    /**
     * 照片
     */
    var trendsImage: String = "",
)
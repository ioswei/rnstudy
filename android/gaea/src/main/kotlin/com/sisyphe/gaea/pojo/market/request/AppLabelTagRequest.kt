package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class AppLabelTagRequest(
    /**
     * 0 独家定制; 1 新品上架; 4 角落好书; 5 精品畅销
     */
    var type: Int
)
package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

/**
 * 新品速递-人气新品商品请求
 */
@Serializable
data class NewBookCategoryRequest(
    /**
     * 分类类型(1:图书 2:文创 3:少儿)
     */
    var categoryType: Int = 1,
)
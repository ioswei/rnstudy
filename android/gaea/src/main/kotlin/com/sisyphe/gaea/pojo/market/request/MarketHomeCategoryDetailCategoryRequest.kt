package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

/**
 * 商城-分类详情-分类请求
 */
@Serializable
data class MarketHomeCategoryDetailCategoryRequest(
    var id: String? = null,
)

package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class NewBookProductRequest(
    /**
     * [分页]当前页码 ,示例值(1)
     */
    var pageNum: Int = 1,
    /**
     * [分页]每页记录数 ,示例值(10)
     */
    var pageSize: Int = 10,
    /**
     * 前台类目编码
     */
    var frontCategoryCode: String? = null,
    /**
     * 分类类型(1:图书 2:文创 3:少儿)
     */
    var categoryType: Int? = null
)
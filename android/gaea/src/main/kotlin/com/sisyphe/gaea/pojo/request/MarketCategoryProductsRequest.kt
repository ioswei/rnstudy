package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class MarketCategoryProductsRequest(

    /**
     * 前台类目编码
     */
    var frontCategoryCode: List<String>? = null,
    /**
     * 商品过滤标记
     */
    var goodsFilterTypeEnums: ArrayList<String>? = null,
    /**
     * 最高价
     */
    var maxPrice: String? = null,
    /**
     * 最低价
     */
    var minPrice: String? = null,
    /**
     * 排序字段
     */
    var orderField: ArrayList<String> = arrayListOf(),
    /**
     * 升序降序,可用值:ASC,DESC
     */
    var orderDirection: String? = null,

    var pageNum: Int = 1,
    var pageSize: Int = 9,
)
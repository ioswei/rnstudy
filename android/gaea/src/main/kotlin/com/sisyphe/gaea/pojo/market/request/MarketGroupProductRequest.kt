package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class MarketGroupProductRequest(
    /**
     * 前台类目编码
     */
    var frontCategoryCode: ArrayList<String>? = null,
    /**
     * 商品过滤标记
     */
    var goodsFilterTypeEnums: ArrayList<String>? = null,
    /**
     * 商品组ID
     */
    var goodsGroupId: String? = null,
    /**
     * 最高价
     */
    var maxPrice: String? = null,
    /**
     * 最低价
     */
    var minPrice: String? = null,
    /**
     * [分页]当前页码
     */
    var pageNum: Int = 1,
    /**
     * [分页]每页记录数
     */
    var pageSize: Int = 10,
    /**
     * 排序字段
     */
    var orderField: ArrayList<String> = arrayListOf(),
    /**
     * 升序降序,可用值:ASC,DESC
     */
    var orderDirection: String? = null,
)
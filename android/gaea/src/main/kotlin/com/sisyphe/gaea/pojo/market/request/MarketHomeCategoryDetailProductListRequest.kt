package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

/**
 * 商城-分类详情-商品请求
 */
@Serializable
data class MarketHomeCategoryDetailProductListRequest(
    /**
     * 分类排序条件：LATEST,最新；SELL,畅销,可用值:LATEST,SELL
     */
    var categoryFloorListSort: String? = null,
    /**
     * 商品过滤标记
     */
    var goodsFilterTypeEnums: MutableList<String?> = mutableListOf(),
    /**
     * 内容分类Id
     */
    var contentCategoryId: String? = null,
    var id: String? = null,
    /**
     * 最高价
     */
    var maxPrice: String? = null,
    /**
     * 最低价
     */
    var minPrice: String? = null,
    /**
     * 升序降序,可用值:ASC,DESC
     */
    //var orderDirection: String? = null,
    /**
     * 排序字段
     */
    //var orderField: MutableList<String>? = null,
    var pageNum: Int = 1,
    var pageSize: Int = 30,

    )

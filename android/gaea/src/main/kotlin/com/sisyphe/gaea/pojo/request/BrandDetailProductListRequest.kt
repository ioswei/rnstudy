package com.sisyphe.gaea.pojo.request

/**
 * 榜单详情商品列表
 */
@kotlinx.serialization.Serializable
class BrandDetailProductListRequest(
    var categoryCode: String,
    var childCategoryCode: String = "",
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    var rankTimeType: BrandDetailFilterType = BrandDetailFilterType.DAY
)
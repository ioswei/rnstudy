package com.sisyphe.gaea.pojo.request

/**
 * 年度榜单详情商品列表
 */
@kotlinx.serialization.Serializable
class AnnualBrandDetailProductListRequest(
    var rankYearSubId: Int,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
)
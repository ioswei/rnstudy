package com.sisyphe.gaea.pojo.request

/**
 * 主题榜单详情商品列表
 */
@kotlinx.serialization.Serializable
class ThemeBrandDetailProductListRequest(
    var id: Int,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    var rankTimeType: BrandDetailFilterType = BrandDetailFilterType.DAY
)
package com.sisyphe.gaea.pojo.request

import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse

/**
 * 热门榜单详情商品列表
 */
@kotlinx.serialization.Serializable
class HotBrandDetailProductListRequest(
    var rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
)
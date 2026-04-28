package com.sisyphe.gaea.pojo.request

import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse

/**
 * 榜单首页-热门关注榜列表
 */
@kotlinx.serialization.Serializable
class BrandHomeHotConcernListRequest(
    var rankTypeEnum: BookDetailBrandResponse.BookDetailBrandEntity.RankType
)
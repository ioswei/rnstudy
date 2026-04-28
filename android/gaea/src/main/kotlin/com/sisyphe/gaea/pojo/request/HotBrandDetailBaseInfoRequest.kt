package com.sisyphe.gaea.pojo.request

import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse

/**
 * 热门关注榜单头部基础信息请求体
 */
@kotlinx.serialization.Serializable
class HotBrandDetailBaseInfoRequest(var rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType)
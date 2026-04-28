package com.sisyphe.gaea.entity.childrens.request

import com.sisyphe.gaea.entity.childrens.response.ChildrenHallBrandListResponse

@kotlinx.serialization.Serializable
data class ChildrenHallBrandProductListRequest(
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    var rankTypeEnum: ChildrenHallBrandListResponse.RankTypeEnum
)
package com.sisyphe.gaea.pojo.request.article

import kotlinx.serialization.Serializable

@Serializable
data class MonthBrandListRequest(var pageNum: Int = 1, var pageSize: Int = 10)
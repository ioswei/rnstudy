package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchRecommendRequest(var pageNum: Int = 1, var pageSize: Int = 6)
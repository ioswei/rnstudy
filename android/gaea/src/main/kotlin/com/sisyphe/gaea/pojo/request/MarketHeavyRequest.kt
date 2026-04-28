package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class MarketHeavyRequest(var pageNum: Int = 0, var pageSize: Int = 10)
package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * Ai荐书动态问题
 */
@Serializable
data class ShopAroundProblemQueryRequest(
    var spuCode: String = "",
)
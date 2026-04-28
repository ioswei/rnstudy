package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * Ai推荐评价
 */
@Serializable
data class ShopAroundDetailAiRecommendReviewRequest(
    var aiRecommendTextReviewType: String = "",
    var spuCode: String = "",
    var aiRecommendTextVersionId: Int = 0
)
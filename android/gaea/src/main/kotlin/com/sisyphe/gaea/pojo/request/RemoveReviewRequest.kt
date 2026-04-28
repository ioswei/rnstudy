package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class RemoveReviewRequest(
    /**
     * 动态id
     */
    var reviewId: String? = null,
)
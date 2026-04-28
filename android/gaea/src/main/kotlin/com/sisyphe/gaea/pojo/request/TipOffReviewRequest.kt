package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class TipOffReviewRequest(
    /**
     * 动态id
     */
    var reviewId: String? = null,
    /**
     * 举报原因code
     */
    var tipoffCode: String? = null,
    /**
     * 举报原因
     */
    var tipoffReason: String? = null,
)
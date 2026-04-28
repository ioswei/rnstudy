package com.sisyphe.gaea.pojo.response

import kotlinx.serialization.Serializable

@Serializable
data class RecommendSignActivityRequest(
    /**
     * 活动Id
     */
    var activityId: String? = "",
)
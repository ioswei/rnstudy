package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class FeedbackRequest(
    var createTime: String? = null,
    var description: String = "",
    var id: Int? = null,
    var name: String = "",
    var type: Int? = null,
    var userId: Int? = null,
)
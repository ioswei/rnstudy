package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class PersonalHomepageGetCommentsRequest(
    /**
     * 类型 1我的评论 2我的赞
     */
    var type: String? = null,
    var userCode: String? = null,
    var beginNum: String? = null,
    var pageSize: String? = null,
)
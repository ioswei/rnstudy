package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 保存用户选择选择的AI推荐标签
 */
@Serializable
data class ShopAroundRecommendRequest(
    var stationCode: String = "",
    /**
     * 推荐ID
     */
    var rcmndId: String? = null,
    /**
     * 推荐请求ID
     */
    var rcmndReqId: String? = null,
    /**
     * 	推荐类型.默认传null,可用值:CHILDREN,CURATED
     */
    var rcmndType: String? = null
)
package com.sisyphe.gaea.pojo.request.user

import kotlinx.serialization.Serializable

/**
 * 领取指定(集合)优惠券
 */
@Serializable
data class ReceiveCouponRequest(
    /**
     * 查询集合
     */
    var activityCode: MutableList<String> = mutableListOf(),
)
package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class CouponListsRequest(
    /**
     * 0 已使用，1 未使用，2 已过期
     */
    var couponStatus: Int = 0,
    /**
     * 券赠送状态: 0=“可赠送+不可赠送” 1=“可赠送” 2=“不可赠送” 3=“赠送中”
     */
    var couponDonateStatus: Int = 0,
    var memberCode: String = "",
    var pageNum: Int = 1,
    var pageSize: Int = 10
)
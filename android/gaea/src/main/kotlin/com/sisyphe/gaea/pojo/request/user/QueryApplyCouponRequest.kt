package com.sisyphe.gaea.pojo.request.user

import kotlinx.serialization.Serializable

/**
 * 获取指定商品(集合)适用的全部优惠券(当前登录用户)
 */
@Serializable
data class QueryApplyCouponRequest(
    /**
     * 评价内容
     */
    var queryBody: MutableList<QueryBody> = mutableListOf(),
    /**
     *
     */
    var filterCouponType: String = "1",
) {
    @Serializable
    data class QueryBody(
        /**
         * 评价内容
         */
        var amount: Int = 0,
        /**
         * skuCode
         */
        var skuCode: String = "",
    )
}
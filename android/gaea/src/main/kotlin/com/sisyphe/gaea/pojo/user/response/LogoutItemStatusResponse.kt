package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class LogoutItemStatusResponse(var `data`: LogoutItemStatus) : SuperResponse() {
    /**
     * 用户优惠券信息
     */
    @Serializable
    data class LogoutItemStatus(
        /**
         * 账号是否安全
         */
        var accountIsSafe: Boolean = false,
        /**
         * 举报
         */
        var disputeIsPass: Boolean = false,
        /**
         * 订单
         */
        var orderIsClear: Boolean = false,
        /**
         * 储值卡
         */
        var storedValueCardIsClear: Boolean = false
    )

}
package com.sisyphe.gaea.entity

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class NewUserAwardResponse(var data: NewUserAwardEntity = NewUserAwardEntity()) : SuperResponse() {

    @Serializable
    data class NewUserAwardEntity(

        /**
         * 是否在活动时间内
         */
        var betweenActivityTime: Boolean = false,
        /**
         * 是否可以显示领取优惠券弹窗
         */
        var userCanGet: Boolean = false,
        /**
         * 是否领取了优惠券
         */
        var hadGet: Boolean = false,
        /**
         * 新人券图片地址
         */
        var logoImage: String = "",
        /**
         * 新人券文案
         */
        var activityText: String = ""
    )
}
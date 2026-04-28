package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CalendarDragonWordAchievementAccumulatedResponse(var data: CalendarDragonWordAchievementAccumulatedEntity? = null) : SuperResponse() {

    @Serializable
    data class CalendarDragonWordAchievementAccumulatedEntity(
        /**
         * 累计点亮信息
         */
        var accumulatedIlluminationInfoList: List<AccumulatedLightingEntity> = arrayListOf(),
        /**
         * 累计点亮活动id
         */
        var id: Int = 0,
        /**
         * 累计点亮多少龙字
         */
        var number: Int = 0,
    ) {

        @Serializable
        data class AccumulatedLightingEntity(
            /**
             * 当前累计点亮节点-完成需要的累计点亮龙字次数
             */
            var accumulatedLightingTimes: Int = 0,
            /**
             * 自定义节点图片url
             */
            var customNodeImageUrl: String = "",
            /**
             * 已领取图片
             */
            var receivedImgUrl: String = "",
            /**
             * 未领取图片
             */
            var unclaimedImgUrl: String = "",
            /**
             * 当前累计点亮活动-id从1开始
             */
            @SerialName("id")
            var ruleId: Int = 0,
            /**
             * 领取状态：0：无法领取，未达到龙字次数 1：待领取，已达到龙字次数 2：已领取
             */
            var isReceive: Int = 0,
        )
    }
}
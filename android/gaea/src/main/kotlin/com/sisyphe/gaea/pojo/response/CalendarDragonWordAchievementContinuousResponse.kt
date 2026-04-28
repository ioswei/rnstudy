package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CalendarDragonWordAchievementContinuousResponse(var data: CalendarDragonWordAchievementContinuousEntity? = null) : SuperResponse() {

    @Serializable
    data class CalendarDragonWordAchievementContinuousEntity(
        /**
         * 签到周期记录
         */
        var checkCycleJson: List<CheckCycleJson> = arrayListOf(),
        /**
         * 签到周期记录-断签历史-端上判断如果这个字段有值，就触发3秒刷新新任务特效，
         * 首先展示checkCycleJsonSignOff的周期任务，然后3秒后展示checkCycleJson的周期任务
         */
        var checkCycleJsonSignOff: List<CheckCycleJson> = arrayListOf(),
        /**
         * 签到周期状态（1：待完成 2:已成功 3：未成功）
         */
        var checkCycleState: Int = 0,
        /**
         * 连续点亮龙字n天
         */
        var day: Int = 0,
        /**
         * 连续点亮活动id
         */
        var id: Int = 0,
        /**
         * 生效结束时间
         */
        var takeEffectEndTime: String = "",
        /**
         * 生效开始时间
         */
        var takeEffectStartTime: String = "",
        /**
         * 是否需要弹框提示奖励： 0 不需要； 1 需要
         */
        var isNeedAlert: Int = 0,
        /**
         * 获取的积分数量
         */
        var popUpDisplayValue: String = "",
    ) {

        @Serializable
        data class CheckCycleJson(
            /**
             * 周期内需点亮日期
             */
            var dateToBeIlluminated: String = "",
            /**
             * 签到周期id，从1开始，如果是配置的7天，则签到周期记录有7条，id从1到7
             */
            @SerialName("id")
            var ruleId: Int = 0,
            /**
             * 领取到的积分
             */
            var integral: String = "",
            /**
             * 点亮状态：1: 待点亮，2: 已点亮，3：未点亮
             */
            var isLitUp: Int = 0,
            /**
             * 是否为特殊节点（神秘大礼），1：是，0：不是
             */
            var isSpecialNodes: Int = 0,
            /**
             * 奖励是否已领取 1：已领取 2：未领取
             */
            var isRewardReceived: Int = 0,
            /**
             * 未点亮图片
             */
            var notIlluminatedImgUrl: String = "",
            /**
             * 已领取图片
             */
            var receivedImgUrl: String = "",
            /**
             * 未领取图片
             */
            var unclaimedImgUrl: String = "",
            /**
             * 特殊节点文案
             */
            var specialNodesText: String = "",
        )
    }
}
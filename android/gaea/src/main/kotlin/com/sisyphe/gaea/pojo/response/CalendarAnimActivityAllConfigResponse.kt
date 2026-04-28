package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarAnimActivityAllConfigResponse(var data: CalendarActivityAllEntity = CalendarActivityAllEntity()) : SuperResponse() {


    @Serializable
    data class CalendarActivityAllEntity(
        /**
         * 活动结束时间
         */
        var activityEndDate: String = "",
        /**
         * 活动开始时间
         */
        var activityStartDate: String = "",
        /**
         * 能否申请 true =可以  false 不可以
         */
        var canApply: Boolean = true,

        var clickConfig: CalendarAnimEntity? = null,

        var guideConfig: CalendarEasterEggEntity? = null

    )


    @Serializable
    data class CalendarEasterEggEntity(
        //1 gif  2 json
        var effectFileType: Int = 0,
        //动效文件内容
        var effectFileUrl: String = "",
        //特效名称
        var effectFileName: String = "",
        //动效播放延迟
        var guideEffectDelay: Float = 0f,
        //动效循环次数
        var guideEffectLoopTimes: Int = 0,
        //1 当天出现一次 2用户未领取时每次都出现
        var guideEffectShowRule: Int = 0,
        //动效出现规则明细
        var guideEffectShowRuleDetail: String = "",
        //动效播放类型，阅历加载完成后
        var guideEffectStartType: Int = 0,
        var guideSizeHeight: Float = 0f,
        var guideSizeWide: Float = 0f,
        //x偏移量
        var guideSizeXOffset: Float = 0f,
        //y偏移量
        var guideSizeYOffset: Float = 0f,
    )


    @Serializable
    data class CalendarAnimEntity(
        //点击前效果
        var clickBeforeEffect: Int = 0,
        //点击时效果
        var clickEffect: Int = 0,
        //点击出错效果
        var clickErrorEffect: Int = -1,
        //触发区域
        var triggerArea: Int = 0,
    )


}
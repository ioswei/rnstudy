package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarAnimGuideConfigResponse(var data: CalendarEasterEggEntity = CalendarEasterEggEntity()) : SuperResponse() {

    @Serializable
    data class CalendarEasterEggEntity(
        //1 gif  2 json
        var effectFileType: Int = 0,
        //动效文件内容
        var effectFileUrl: String = "",
        //动效播放延迟
        var guideEffectDelay: Int = 0,
        //动效循环次数
        var guideEffectLoopTimes: Int = 0,
        //1 当天出现一次 2用户未领取时每次都出现 3用户领取时，没几个小时出现
        var guideEffectShowRule: Int = 0,
        //动效出现规则明细
        var guideEffectShowRuleDetail: String = "",
        //动效播放类型，阅历加载完成后
        var guideEffectStartType: Int = 0,
        var guideSizeHeight: Float = 0f,
        var guideSizeWide: Float = 0f,
        //x偏移量
        var guideSizeXOffset: Int = 0,
        //y偏移量
        var guideSizeYOffset: Int = 0,
    )


}
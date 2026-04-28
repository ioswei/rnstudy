package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarScanResponse(var data: CalendarScanEntity? = null) : SuperResponse() {

    @Serializable
    data class CalendarScanEntity(
        var calendarDate: String = "",
        /**
         * 阅历类型 1 普通； 2 龙版
         */
        var calendarType: Int = 0,
        /**
         * 识别渠道
         */
        var recognizeType: Int = 0,
    )
}
package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class CalendarEasterEggRequest(
    /**
     * 彩蛋id
     */
    val activityId: Int,
    /**
     * 阅历类型 1 普通版； 2 龙版
     */
    val calendarType: Int
)
package com.sisyphe

import kotlinx.serialization.Serializable

/**
 * 活动日历通知对象
 */
@Serializable
data class CalendarEntity(
    /**
     * 日历事件标题
     */
    var title: String = "",
    /**
     * 开始时间的 unix 时间戳
     */
    var startTime: Long = 0L,
    /**
     * 是否全天事件，默认 false
     */
    var allDay: Boolean = false,
    /**
     * 事件说明
     */
    var description: String = "",
    /**
     * 结束时间的 unix 时间戳，默认与开始时间相同
     */
    var endTime: Long = 0L,
    /**
     * 是否提醒，默认 true
     */
    var alarm: Boolean = true,
    /**
     * 提前提醒量
     */
    var alarmOffset: Long = 0L,
    /**
     * 唯一标识
     */
    var id: String = ""
)
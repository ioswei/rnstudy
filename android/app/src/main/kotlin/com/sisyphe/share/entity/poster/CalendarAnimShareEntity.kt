package com.sisyphe.share.entity.poster

import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.totoro.tracker.PosterShareTracker
import kotlinx.parcelize.Parcelize

/**
 * 阅历分享数据
 */
@Parcelize
data class CalendarAnimShareEntity(
    var calendarEntity: CalendarListResponse.CalendarEntity,
    var shareUrl: String = "CalendarListResponse.CalendarEntity",
    /**
     * 阅历类型（该字段扫码触发跳转生效） 1 普通； 2 龙版
     */
    var calendarType: Int,
) : PosterShareTracker
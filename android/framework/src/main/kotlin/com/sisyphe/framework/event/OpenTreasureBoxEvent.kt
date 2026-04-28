package com.sisyphe.framework.event

/**
 * 打开宝箱成功时间
 * activityId 活动id
 * isNormCalendar ture  普通版 false 生肖版
 */
data class OpenTreasureBoxEvent(var activityId: Int, var isNormCalendar: Boolean)
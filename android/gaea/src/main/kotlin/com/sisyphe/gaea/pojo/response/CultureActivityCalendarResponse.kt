package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 获取文化活动日历
 */
@Serializable
data class CultureActivityCalendarResponse(var data: MutableList<String>? = null) : SuperResponse()
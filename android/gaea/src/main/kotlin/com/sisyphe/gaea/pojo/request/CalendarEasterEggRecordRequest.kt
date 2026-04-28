package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class CalendarEasterEggRecordRequest(var pageNum: Int = 1, val pageSize: Int = 10)
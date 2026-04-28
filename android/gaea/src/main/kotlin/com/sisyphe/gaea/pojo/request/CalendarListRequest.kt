package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class CalendarListRequest(var dateList: MutableList<String>)
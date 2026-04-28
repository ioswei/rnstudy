package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ThemeSearchBookMySubscribe(val topicSubRequest: String,val pageNum: Int = 1, val pageSize: Int = 10)

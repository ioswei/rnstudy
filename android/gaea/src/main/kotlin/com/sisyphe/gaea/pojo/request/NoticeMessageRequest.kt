package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class NoticeMessageRequest(
    val pageNum: Int = 1,
    val pageSize: Int = 10,
    val tagList: ArrayList<Int> = arrayListOf(1)
)
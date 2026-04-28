package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchShareUsersRequest(
    var nickName: String = "",
    var pageNum: Int = 1,
    var pageSize: Int = 10
)
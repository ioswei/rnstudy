package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteBookSelectionListRequest(
    var pageSize: Int = 10,
    var pageNum: Int = 1,
    var userCode: String? = null,
    /*1过滤 null不过滤*/
    var disabledFilter: String? = null,
)
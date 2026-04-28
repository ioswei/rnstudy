package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ExclusiveFilterResponse(var data: MutableList<FilterItemsInfos> = mutableListOf()) : SuperResponse()

@Serializable
data class FilterItemsInfos(
    /**
     *标签code
     */
    var tagCode: String = "",
    /**
     *标签名称
     */
    var tagName: String = "",
)
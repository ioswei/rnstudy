package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ReadMsgRequest(
    var tagList: MutableList<String>? = null,
)
package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ClickReginRequest(
    /**
     * 动态id
     */
    var area: Int = 0,
)
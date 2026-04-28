package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class UserLuckyDrawPrizeCancelRequest(
    /**
     * 再抽一次的消耗令牌
     */
    var againToken: String? = null,
)
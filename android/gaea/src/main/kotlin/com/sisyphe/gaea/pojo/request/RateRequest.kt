package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 后台新增统计
 */
@Serializable
data class RateRequest(

    /**
     * 关联业务ID，允许null
     */
    var refId: String? = null,

    /**
     * 1卡片、2书单、3商品（废弃）、4阅历浏览数、5阅历分享、6阅历商品点击
     */
    var type: String? = null,
)
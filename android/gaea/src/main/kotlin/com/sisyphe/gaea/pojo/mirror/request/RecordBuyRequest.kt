package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

/**
 * 记录商品加购物车
 */
@Serializable
data class RecordBuyRequest(
    /**
     * 数量
     */
    var quantity: Int? = null,
    /**
     * 商品编码
     */
    var spuCode: String? = null,
    /**
     * 站点编码
     */
    var stationCode: String? = null
)
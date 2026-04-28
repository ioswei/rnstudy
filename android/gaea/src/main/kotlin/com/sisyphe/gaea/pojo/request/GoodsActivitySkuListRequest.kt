package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GoodsActivitySkuListRequest(
    var skuCode: String,
    var quantity: Int,
    /**
     * COMBO,SKU
     */
    var goodsTypeEnum: String,
)
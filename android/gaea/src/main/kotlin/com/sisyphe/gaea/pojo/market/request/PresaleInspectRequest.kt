package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class PresaleInspectRequest(
    /**
     * 预售购买数量
     */
    var amount: Int = 0,
    /**
     * 预售ID
     */
    var id: String? = null,

    var skuCode: String,

    /**
     * 购买类型： SKU 商品； COMBO 组合
     */
    var goodsTypeEnum: String = "SKU"
)